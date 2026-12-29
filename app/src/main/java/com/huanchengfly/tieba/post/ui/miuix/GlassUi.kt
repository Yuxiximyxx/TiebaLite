package com.huanchengfly.tieba.post.ui.miuix

import android.content.Context
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.material.SnackbarHostState
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastCoerceAtMost
import androidx.compose.ui.util.fastFirstOrNull
import androidx.compose.ui.util.lerp
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.colorControls
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.highlight.Highlight
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Switch
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Back
import top.yukonga.miuix.kmp.icon.extended.Search
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tanh

/** Page background-only sampling layer (never contains any glass layer). */
val LocalPageBackdrop = compositionLocalOf<LayerBackdrop?> { null }

/** Top bar progressive blur output sampling layer (non-glass content blur). */
val LocalTopBarBackdrop = compositionLocalOf<LayerBackdrop?> { null }

/** Shared page content sampling layer (recorded outside any glass overlay). */
val LocalContentBackdrop = compositionLocalOf<LayerBackdrop?> { null }

/**
 * Automatic degradation states (§4.7): powerSave & reduceMotion.
 * Refreshed in Activity onResume().
 */
object GlassDegrade {
    var powerSave by mutableStateOf(false)
        private set
    var reduceMotion by mutableStateOf(false)
        private set

    fun refresh(context: Context) {
        powerSave = runCatching {
            val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
            pm?.isPowerSaveMode == true
        }.getOrDefault(false)
        reduceMotion = runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            ) == 0f
        }.getOrDefault(false)
    }
}

@Composable
fun isDarkSurface(): Boolean = MiuixTheme.colorScheme.surfaceContainer.luminance() < 0.5f

@Composable
fun topBarGlassBackdrop(): LayerBackdrop? {
    if (!GlassPrefs.glassEnabled) return null
    val pageBackdrop = LocalPageBackdrop.current ?: return null
    return LocalTopBarBackdrop.current ?: pageBackdrop
}

/** Provides a pure opaque background sampling layer for subpages/activities. */
@Composable
fun GlassBackdropHost(
    backdrop: LayerBackdrop?,
    background: Color,
    backgroundBrush: Brush? = null,
    content: @Composable () -> Unit,
) {
    val activeBackdrop = if (GlassPrefs.glassEnabled) backdrop else null
    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (activeBackdrop != null) Modifier.layerBackdrop(activeBackdrop)
                    else Modifier,
                )
                .background(background)
                .then(
                    if (backgroundBrush != null) Modifier.background(backgroundBrush)
                    else Modifier,
                ),
        )
        CompositionLocalProvider(LocalPageBackdrop provides activeBackdrop) {
            content()
        }
    }
}

@Composable
fun liquidGlassTint(): Color = DesignTokens.glassTint(isDarkSurface())

/**
 * Unified LIQUID glass effect chain (Kyant backdrop 2.0.1, exact MagicCube recipe).
 * Power-save mode automatically disables chromatic aberration and dims highlight.
 */
fun Modifier.liquidGlass(
    backdrop: LayerBackdrop,
    shape: Shape,
    tint: Color,
    layerBlock: (GraphicsLayerScope.() -> Unit)? = null,
): Modifier {
    val powerSave = GlassDegrade.powerSave
    return drawBackdrop(
        backdrop = backdrop,
        shape = { shape },
        effects = {
            colorControls(saturation = 1.5f)
            blur(8.dp.toPx())
            lens(
                refractionHeight = min(24.dp.toPx(), size.minDimension / 2f),
                refractionAmount = min(24.dp.toPx(), size.minDimension),
                chromaticAberration = !powerSave,
            )
        },
        highlight = { Highlight(alpha = if (powerSave) 0.45f else 0.85f) },
        shadow = { null },
        layerBlock = layerBlock,
        onDrawSurface = { drawRect(tint) },
    )
}

/** Drag deformation state (InteractiveHighlight parameters, MagicCube reference). */
private class DragDeformState(private val animationScope: CoroutineScope) {
    private val pressSpec = spring<Float>(0.5f, 300f, 0.001f)
    private val positionSpec = spring(0.5f, 300f, Offset.VisibilityThreshold)
    private val pressAnim = Animatable(0f, 0.001f)
    private val positionAnim =
        Animatable(Offset.Zero, Offset.VectorConverter, Offset.VisibilityThreshold)
    private var startPosition = Offset.Zero

    val pressProgress: Float get() = pressAnim.value
    val offset: Offset get() = positionAnim.value - startPosition

    fun press(position: Offset) {
        startPosition = position
        animationScope.launch {
            launch { pressAnim.animateTo(1f, pressSpec) }
            launch { positionAnim.snapTo(startPosition) }
        }
    }

    fun dragTo(position: Offset) {
        animationScope.launch { positionAnim.snapTo(position) }
    }

    fun release() {
        animationScope.launch {
            launch { pressAnim.animateTo(0f, pressSpec) }
            launch { positionAnim.animateTo(startPosition, positionSpec) }
        }
    }
}

/**
 * Floating liquid glass circular action button (§2.9, §4.5, §4.8).
 * Icon & optional border live INSIDE the deform layer so they stretch/rebound together
 * with the glass surface (MagicCube reference).
 */
@Composable
fun GlassActionButton(
    backdrop: LayerBackdrop?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = DesignTokens.TopBarCircleButtonSize,
    borderColor: Color? = null,
    content: @Composable () -> Unit,
) {
    val activeBackdrop = if (GlassPrefs.glassEnabled) backdrop else null
    if (activeBackdrop == null) {
        val dark = isDarkSurface()
        val fallbackBorder = borderColor ?: DesignTokens.cardBorder(dark)
        Box(
            modifier = modifier
                .size(size)
                .shadow(4.dp, CircleShape, clip = false)
                .background(DesignTokens.cardSurface(dark), CircleShape)
                .border(1.dp, fallbackBorder, CircleShape)
                .clip(CircleShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            content()
        }
        return
    }
    val animationScope = rememberCoroutineScope()
    val deform = remember(animationScope) { DragDeformState(animationScope) }
    val reduceMotion = GlassDegrade.reduceMotion
    val deformLayer: GraphicsLayerScope.() -> Unit = deformLayer@{
        if (reduceMotion) return@deformLayer
        val width = this.size.width
        val height = this.size.height
        val progress = deform.pressProgress
        val scale = lerp(1f, 1f + 4.dp.toPx() / height, progress)
        val maxOffset = this.size.minDimension
        val initialDerivative = 0.05f
        val offset = deform.offset
        translationX = maxOffset * tanh(initialDerivative * offset.x / maxOffset)
        translationY = maxOffset * tanh(initialDerivative * offset.y / maxOffset)
        val maxDragScale = 4.dp.toPx() / height
        val offsetAngle = atan2(offset.y, offset.x)
        scaleX = scale +
            maxDragScale * abs(cos(offsetAngle) * offset.x / this.size.maxDimension) *
            (width / height).fastCoerceAtMost(1f)
        scaleY = scale +
            maxDragScale * abs(sin(offsetAngle) * offset.y / this.size.maxDimension) *
            (height / width).fastCoerceAtMost(1f)
    }
    val dark = isDarkSurface()
    val contourBorder = borderColor ?: DesignTokens.glassBorder(dark)
    Box(
        modifier = modifier
            .size(size)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                onClick { onClick(); true }
            }
            .pointerInput(onClick) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    down.consume()
                    deform.press(down.position)
                    var dragged = false
                    var lastChange: PointerInputChange? = null
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.fastFirstOrNull { it.id == down.id }
                        if (change == null) break
                        lastChange = change
                        if (!change.pressed) break
                        change.consume()
                        deform.dragTo(change.position)
                        if ((change.position - down.position).getDistance() > viewConfiguration.touchSlop) {
                            dragged = true
                        }
                    }
                    deform.release()
                    if (lastChange?.changedToUpIgnoreConsumed() == true && !dragged) {
                        onClick()
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .liquidGlass(activeBackdrop, CircleShape, liquidGlassTint(), deformLayer)
                .clip(CircleShape),
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer(deformLayer)
                .border(1.dp, contourBorder, CircleShape),
        )
        // Icon lives inside the deform layer (MagicCube rule)
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer(deformLayer),
            contentAlignment = Alignment.Center,
        ) {
            content()
        }
    }
}

/** Solid Miuix group card (§3 & §4.2): uniform 16dp radius, #FFFFFF / #242424 surface. */
@Composable
fun MiuixGroupCard(
    modifier: Modifier = Modifier,
    innerPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val dark = isDarkSurface()
    val shape = RoundedCornerShape(DesignTokens.CardCornerRadius)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(DesignTokens.cardSurface(dark), shape)
            .padding(innerPadding),
        content = content,
    )
}

/** Section header with 3dp vertical primary bar + 14sp Medium text (§4.1 / §4.4). */
@Composable
fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
    textColor: Color = MiuixTheme.colorScheme.onBackground,
    insideMargin: PaddingValues = PaddingValues(
        start = DesignTokens.ContentPadding,
        end = DesignTokens.ContentPadding,
        top = DesignTokens.GroupTitleTopPadding,
        bottom = DesignTokens.GroupTitleBottomPadding,
    ),
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(insideMargin),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(DesignTokens.SectionBarWidth)
                .height(DesignTokens.SectionBarHeight)
                .clip(RoundedCornerShape(2.dp))
                .background(MiuixTheme.colorScheme.primary),
        )
        Spacer(Modifier.width(DesignTokens.SectionBarGap))
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = textColor,
        )
        if (trailing != null) {
            trailing()
        }
    }
}

@Composable
fun GlassBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val layoutDirection = LocalLayoutDirection.current
    GlassActionButton(
        backdrop = topBarGlassBackdrop(),
        onClick = onClick,
        modifier = modifier,
    ) {
        Icon(
            imageVector = MiuixIcons.Back,
            contentDescription = "返回",
            tint = MiuixTheme.colorScheme.onSurface,
            modifier = Modifier
                .size(DesignTokens.TopBarIconSize)
                .graphicsLayer {
                    if (layoutDirection == LayoutDirection.Rtl) scaleX = -1f
                },
        )
    }
}

@Composable
fun TopBarBackButton(onClick: () -> Unit) {
    Box(modifier = Modifier.padding(start = DesignTokens.ContentPadding)) {
        GlassBackButton(onClick = onClick)
    }
}

@Composable
fun TopBarActions(content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier.padding(end = DesignTokens.ContentPadding),
        horizontalArrangement = Arrangement.spacedBy(DesignTokens.ActionButtonGap),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

/**
 * Unified subpage top bar (§4.1 & §4.8):
 * Outer margin 16dp, action gap 8dp, centered title, independent glass buttons.
 */
@Composable
fun SubpageTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    SubpageTopBar(
        titleContent = {
            Text(
                text = title,
                style = MiuixTheme.textStyles.title3,
                fontWeight = FontWeight.SemiBold,
                color = MiuixTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        onBack = onBack,
        actions = actions,
    )
}

/**
 * Custom-title overload of [SubpageTopBar] for pages needing subtitle / animated title / avatar
 * while keeping the exact same 48dp glass buttons, 16dp edge margin, and 8dp action gap.
 */
@Composable
fun SubpageTopBar(
    titleContent: @Composable () -> Unit,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    titleHorizontalPadding: Dp = DesignTokens.TopBarTitleHorizontalPadding,
    applyStatusBarsPadding: Boolean = true,
    navigationButton: (@Composable () -> Unit)? = null,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (applyStatusBarsPadding) Modifier.statusBarsPadding() else Modifier)
            .height(DesignTokens.TopBarHeight),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = titleHorizontalPadding),
            contentAlignment = Alignment.Center,
        ) {
            titleContent()
        }
        if (navigationButton != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = DesignTokens.ContentPadding),
            ) {
                navigationButton()
            }
        } else if (onBack != null) {
            GlassBackButton(
                onClick = onBack,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = DesignTokens.ContentPadding),
            )
        }
        Row(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = DesignTokens.ContentPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DesignTokens.ActionButtonGap),
            content = actions,
        )
    }
}

@Composable
fun SubpageScaffold(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    backgroundColor: Color = MiuixTheme.colorScheme.surface,
    snackbarHostState: SnackbarHostState? = null,
    fadeColor: Color = backgroundColor,
    content: @Composable (topPadding: Dp) -> Unit,
) {
    BlurTopBarScaffold(
        topBar = {
            SubpageTopBar(title = title, onBack = onBack, actions = actions)
        },
        initialTopBarHeight = statusBarTopInset() + DesignTokens.TopBarHeight,
        backgroundColor = backgroundColor,
        snackbarHostState = snackbarHostState,
        fadeColor = fadeColor,
        content = content,
    )
}

/**
 * Floating dialog shell (§4.7): scrim has NO animation, panel capped at 75% screen height,
 * horizontal margin 24dp, real liquid glass when enabled & backdrop provided.
 */
@Composable
fun GlassDialogShell(
    show: Boolean,
    backdrop: LayerBackdrop?,
    onDismiss: () -> Unit,
    dismissOnClickOutside: Boolean = true,
    imePadding: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (show) {
        BackHandler(onBack = onDismiss)
    }
    val reduceMotion = GlassDegrade.reduceMotion
    val activeBackdrop = if (GlassPrefs.glassEnabled) backdrop else null
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .then(if (imePadding) Modifier.imePadding() else Modifier),
    ) {
        if (show) {
            // Scrim has NO animation per §4.7
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DesignTokens.DialogScrim)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        if (dismissOnClickOutside) onDismiss()
                    },
            )
        }
        AnimatedVisibility(
            visible = show,
            modifier = Modifier.align(Alignment.Center),
            enter = if (reduceMotion) fadeIn() else fadeIn() + scaleIn(initialScale = 0.92f),
            exit = if (reduceMotion) fadeOut() else fadeOut() + scaleOut(targetScale = 0.92f),
        ) {
            val shape = RoundedCornerShape(DesignTokens.DialogCornerRadius)
            val dark = isDarkSurface()
            val shadowColor = Color.Black.copy(alpha = if (dark) 0.22f else 0.10f)
            val borderColor = DesignTokens.cardBorder(dark)
            Box(
                modifier = Modifier
                    .padding(horizontal = DesignTokens.DialogHorizontalMargin)
                    .fillMaxWidth()
                    .heightIn(max = this@BoxWithConstraints.maxHeight * 0.75f)
                    .shadow(
                        elevation = 10.dp,
                        shape = shape,
                        clip = false,
                        ambientColor = shadowColor,
                        spotColor = shadowColor,
                    )
                    .then(
                        if (activeBackdrop != null) {
                            Modifier
                                .liquidGlass(activeBackdrop, shape, liquidGlassTint())
                                .border(1.dp, borderColor, shape)
                        } else {
                            Modifier
                                .background(DesignTokens.cardSurface(dark), shape)
                                .border(1.dp, borderColor, shape)
                        },
                    )
                    .clip(shape),
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    content = content,
                )
            }
        }
    }
}

@Composable
fun GlassConfirmDialog(
    show: Boolean,
    backdrop: LayerBackdrop?,
    title: String,
    summary: String,
    cancelText: String,
    confirmText: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    GlassDialogShell(show = show, backdrop = backdrop, onDismiss = onDismiss) {
        Text(
            text = title,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = MiuixTheme.colorScheme.onSurface,
        )
        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState()),
        ) {
            Text(
                text = summary,
                fontSize = 14.sp,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp),
        ) {
            TextButton(
                text = cancelText,
                onClick = onDismiss,
                modifier = Modifier.weight(1f),
                cornerRadius = DesignTokens.DialogButtonCornerRadius,
                minHeight = DesignTokens.PrimaryButtonHeight,
            )
            Spacer(Modifier.width(12.dp))
            TextButton(
                text = confirmText,
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColorsPrimary(),
                modifier = Modifier.weight(1f),
                cornerRadius = DesignTokens.DialogButtonCornerRadius,
                minHeight = DesignTokens.PrimaryButtonHeight,
            )
        }
    }
}

/** Global GlassToast singleton (§4.5): short 2.5s / long 4s, new replaces old. */
object GlassToast {
    data class Msg(val text: String, val long: Boolean, val seq: Int)

    var current by mutableStateOf<Msg?>(null)
        private set

    private var seq = 0
    private var hostCount = 0

    fun show(text: String, long: Boolean = false, fallback: Context? = null) {
        if (hostCount == 0 && fallback != null) {
            Toast.makeText(
                fallback,
                text,
                if (long) Toast.LENGTH_LONG else Toast.LENGTH_SHORT,
            ).show()
            return
        }
        current = Msg(text, long, ++seq)
    }

    internal fun dismiss(seq: Int) {
        if (current?.seq == seq) current = null
    }

    internal fun hostAttached() { hostCount++ }
    internal fun hostDetached() { hostCount = (hostCount - 1).coerceAtLeast(0) }
}

@Composable
fun GlassToastHost(
    backdrop: LayerBackdrop?,
    modifier: Modifier = Modifier,
) {
    DisposableEffect(Unit) {
        GlassToast.hostAttached()
        onDispose { GlassToast.hostDetached() }
    }
    val msg = GlassToast.current
    var lastMsg by remember { mutableStateOf<GlassToast.Msg?>(null) }
    LaunchedEffect(msg) {
        if (msg != null) lastMsg = msg
    }
    LaunchedEffect(msg?.seq) {
        val shown = msg ?: return@LaunchedEffect
        delay(if (shown.long) 4000L else 2500L)
        GlassToast.dismiss(shown.seq)
    }
    val activeBackdrop = if (GlassPrefs.glassEnabled) backdrop else null
    val reduceMotion = GlassDegrade.reduceMotion
    AnimatedVisibility(
        visible = msg != null,
        enter = if (reduceMotion) fadeIn() else fadeIn() + scaleIn(initialScale = 0.92f),
        exit = if (reduceMotion) fadeOut() else fadeOut() + scaleOut(targetScale = 0.95f),
        modifier = modifier,
    ) {
        val shape = RoundedCornerShape(22.dp)
        val dark = isDarkSurface()
        val shadowColor = Color.Black.copy(alpha = if (dark) 0.22f else 0.10f)
        Box(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .widthIn(max = 340.dp)
                .shadow(
                    elevation = 10.dp,
                    shape = shape,
                    clip = false,
                    ambientColor = shadowColor,
                    spotColor = shadowColor,
                )
                .then(
                    if (activeBackdrop != null) {
                        Modifier.liquidGlass(activeBackdrop, shape, liquidGlassTint())
                    } else {
                        Modifier
                            .background(DesignTokens.cardSurface(dark), shape)
                            .border(1.dp, DesignTokens.cardBorder(dark), shape)
                    },
                )
                .clip(shape)
                .padding(horizontal = 18.dp, vertical = 11.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = lastMsg?.text.orEmpty(),
                fontSize = 14.sp,
                color = MiuixTheme.colorScheme.onSurface,
            )
        }
    }
}

/** Global Help (?) dialog host (§2.8 / §4.7): left-aligned, no "知道了" button. */
object GlassHelp {
    data class Msg(val title: String, val body: String, val seq: Int)

    var current by mutableStateOf<Msg?>(null)
        private set

    private var seq = 0
    private var hostCount = 0
    val hostPresent: Boolean get() = hostCount > 0

    fun show(title: String, body: String) {
        current = Msg(title, body, ++seq)
    }

    internal fun dismiss() { current = null }
    internal fun hostAttached() { hostCount++ }
    internal fun hostDetached() { hostCount = (hostCount - 1).coerceAtLeast(0) }
}

@Composable
private fun GlassHelpDialog(
    msg: GlassHelp.Msg?,
    backdrop: LayerBackdrop?,
    onDismiss: () -> Unit,
) {
    var lastMsg by remember { mutableStateOf<GlassHelp.Msg?>(null) }
    LaunchedEffect(msg) {
        if (msg != null) lastMsg = msg
    }
    GlassDialogShell(show = msg != null, backdrop = backdrop, onDismiss = onDismiss) {
        Text(
            text = lastMsg?.title.orEmpty(),
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = MiuixTheme.colorScheme.onSurface,
        )
        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState()),
        ) {
            Text(
                text = lastMsg?.body.orEmpty(),
                fontSize = 14.sp,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

@Composable
fun GlassHelpHost(backdrop: LayerBackdrop?) {
    DisposableEffect(Unit) {
        GlassHelp.hostAttached()
        onDispose { GlassHelp.hostDetached() }
    }
    GlassHelpDialog(
        msg = GlassHelp.current,
        backdrop = backdrop,
        onDismiss = { GlassHelp.dismiss() },
    )
}

@Composable
fun HelpIcon(title: String, body: String, modifier: Modifier = Modifier) {
    var localShow by remember { mutableStateOf(false) }
    Box(
        modifier = modifier
            .size(DesignTokens.InlineTouchTargetMin)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) {
                if (GlassHelp.hostPresent) {
                    GlassHelp.show(title, body)
                } else {
                    localShow = true
                }
            }
            .semantics {
                role = Role.Button
                onClick(label = "查看${title}说明") { true }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .border(1.dp, MiuixTheme.colorScheme.onSurfaceVariantSummary, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "?",
                fontSize = 12.sp,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            )
        }
    }
    if (localShow) {
        GlassHelpDialog(
            msg = GlassHelp.Msg(title, body, 0),
            backdrop = LocalPageBackdrop.current,
            onDismiss = { localShow = false },
        )
    }
}

@Composable
fun HelpSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    summary: String? = null,
    help: String? = null,
    enabled: Boolean = true,
) {
    val contentAlpha = if (enabled) 1f else DesignTokens.SettingsDisabledAlpha
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = DesignTokens.SettingsRowMinHeight)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = enabled,
            ) { onCheckedChange(!checked) }
            .padding(horizontal = DesignTokens.CardInnerPadding, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = DesignTokens.CardGap)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    color = MiuixTheme.colorScheme.onSurface.copy(alpha = contentAlpha),
                )
                if (help != null) {
                    HelpIcon(title = title, body = help)
                }
            }
            if (summary != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = summary,
                    fontSize = 13.sp,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary.copy(alpha = contentAlpha),
                )
            }
        }
        Box(modifier = Modifier.alpha(contentAlpha)) {
            Switch(
                checked = checked,
                onCheckedChange = { if (enabled) onCheckedChange(it) },
            )
        }
    }
}

@Composable
fun HelpRow(
    title: String,
    summary: String? = null,
    help: String? = null,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    endContent: @Composable () -> Unit = {},
) {
    val contentAlpha = if (enabled) 1f else DesignTokens.SettingsDisabledAlpha
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = DesignTokens.SettingsRowMinHeight)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        enabled = enabled,
                        onClick = onClick,
                    )
                } else Modifier,
            )
            .padding(horizontal = DesignTokens.CardInnerPadding, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = DesignTokens.CardGap)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    color = MiuixTheme.colorScheme.onSurface.copy(alpha = contentAlpha),
                )
                if (help != null) {
                    HelpIcon(title = title, body = help)
                }
            }
            if (summary != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = summary,
                    fontSize = 13.sp,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary.copy(alpha = contentAlpha),
                )
            }
        }
        endContent()
    }
}

/** Global dialog registry so dialogs render OUTSIDE content sampling tree (no self-ref). */
object GlassDialogRegistry {
    class Req(
        val seq: Int,
        val title: String?,
        val dismissOnClickOutside: Boolean,
        val onDismiss: () -> Unit,
        val buttons: (@Composable () -> Unit)?,
        val content: @Composable () -> Unit,
    )

    var current by mutableStateOf<Req?>(null)
        private set

    private var seq = 0
    private var hostCount = 0
    val hostPresent: Boolean get() = hostCount > 0

    internal fun register(
        title: String?,
        dismissOnClickOutside: Boolean,
        onDismiss: () -> Unit,
        buttons: (@Composable () -> Unit)?,
        content: @Composable () -> Unit,
    ): Int {
        val id = ++seq
        current = Req(id, title, dismissOnClickOutside, onDismiss, buttons, content)
        return id
    }

    internal fun update(
        id: Int,
        title: String?,
        dismissOnClickOutside: Boolean,
        onDismiss: () -> Unit,
        buttons: (@Composable () -> Unit)?,
        content: @Composable () -> Unit,
    ) {
        if (current?.seq == id) {
            current = Req(id, title, dismissOnClickOutside, onDismiss, buttons, content)
        }
    }

    internal fun unregister(id: Int) {
        if (current?.seq == id) current = null
    }

    internal fun hostAttached() { hostCount++ }
    internal fun hostDetached() { hostCount = (hostCount - 1).coerceAtLeast(0) }
}

@Composable
fun GlassDialog(
    show: Boolean,
    title: String? = null,
    onDismiss: () -> Unit,
    dismissOnClickOutside: Boolean = true,
    buttons: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    if (GlassDialogRegistry.hostPresent) {
        var reqId by remember { mutableStateOf<Int?>(null) }
        SideEffect {
            if (show) {
                val id = reqId
                if (id == null) {
                    reqId = GlassDialogRegistry.register(title, dismissOnClickOutside, onDismiss, buttons, content)
                } else {
                    GlassDialogRegistry.update(id, title, dismissOnClickOutside, onDismiss, buttons, content)
                }
            } else {
                reqId?.let { GlassDialogRegistry.unregister(it) }
                reqId = null
            }
        }
        DisposableEffect(Unit) {
            onDispose { reqId?.let { GlassDialogRegistry.unregister(it) } }
        }
        return
    }
    GlassDialogSurface(
        show = show,
        title = title,
        backdrop = LocalPageBackdrop.current,
        onDismiss = onDismiss,
        dismissOnClickOutside = dismissOnClickOutside,
        buttons = buttons,
        content = content,
    )
}

@Composable
fun GlassDialogHost(backdrop: LayerBackdrop?) {
    DisposableEffect(Unit) {
        GlassDialogRegistry.hostAttached()
        onDispose { GlassDialogRegistry.hostDetached() }
    }
    val req = GlassDialogRegistry.current
    var lastReq by remember { mutableStateOf<GlassDialogRegistry.Req?>(null) }
    LaunchedEffect(req) { if (req != null) lastReq = req }
    val shown = req ?: lastReq
    GlassDialogSurface(
        show = req != null,
        title = shown?.title,
        backdrop = backdrop,
        onDismiss = { shown?.onDismiss?.invoke() },
        dismissOnClickOutside = shown?.dismissOnClickOutside ?: true,
        buttons = shown?.buttons,
    ) {
        shown?.content?.invoke()
    }
}

@Composable
private fun GlassDialogSurface(
    show: Boolean,
    title: String?,
    backdrop: LayerBackdrop?,
    onDismiss: () -> Unit,
    dismissOnClickOutside: Boolean,
    buttons: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    GlassDialogShell(
        show = show,
        backdrop = backdrop,
        onDismiss = onDismiss,
        dismissOnClickOutside = dismissOnClickOutside,
        imePadding = true,
    ) {
        if (title != null) {
            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = MiuixTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 12.dp),
            )
        }
        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState()),
        ) {
            content()
        }
        if (buttons != null) {
            Spacer(Modifier.height(16.dp))
            buttons()
        }
    }
}

/** Single-select capsule / filter chip (§2.3, §4.6): height 36dp, full pill, h-pad 14dp. */
@Composable
fun FilterChip(
    backdrop: LayerBackdrop?,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    val activeBackdrop = if (GlassPrefs.glassEnabled) backdrop else null
    val shape = RoundedCornerShape(DesignTokens.CapsuleRowHeight / 2)
    val dark = isDarkSurface()
    val shadowColor = Color.Black.copy(alpha = if (dark) 0.22f else 0.10f)
    val borderColor = DesignTokens.glassBorder(dark)
    Row(
        modifier = modifier
            .height(DesignTokens.CapsuleRowHeight)
            .shadow(
                elevation = 6.dp,
                shape = shape,
                clip = false,
                ambientColor = shadowColor,
                spotColor = shadowColor,
            )
            .then(
                when {
                    selected -> Modifier.background(MiuixTheme.colorScheme.primary, shape)
                    activeBackdrop != null -> Modifier
                        .liquidGlass(activeBackdrop, shape, liquidGlassTint())
                        .border(1.dp, borderColor, shape)
                    else -> Modifier
                        .background(DesignTokens.cardSurface(dark), shape)
                        .border(1.dp, borderColor, shape)
                },
            )
            .clip(shape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = LocalIndication.current,
                onClick = onClick,
            )
            .padding(horizontal = DesignTokens.CapsuleRowHorizontalPadding),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@Composable
fun FloatingFilterChips(
    backdrop: LayerBackdrop?,
    labels: List<String>,
    selectedLabel: String,
    onSelect: (String) -> Unit,
    onSearch: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val scrollState = remember(labels) { ScrollState(0) }
    val chipBounds = remember(labels) { mutableStateMapOf<String, IntRange>() }
    var viewportWidth by remember(labels) { mutableStateOf(0) }
    val density = LocalDensity.current
    var programmaticScroll by remember(labels) { mutableStateOf(false) }
    var lastUserScrollAt by remember(labels) { mutableStateOf(0L) }
    LaunchedEffect(scrollState) {
        snapshotFlow { scrollState.isScrollInProgress }.collect { scrolling ->
            if (scrolling && !programmaticScroll) {
                lastUserScrollAt = System.currentTimeMillis()
            }
        }
    }
    val selectedBounds = chipBounds[selectedLabel]
    LaunchedEffect(selectedLabel, selectedBounds, viewportWidth) {
        val bounds = selectedBounds ?: return@LaunchedEffect
        if (viewportWidth <= 0) return@LaunchedEffect
        if (System.currentTimeMillis() - lastUserScrollAt < 800L) return@LaunchedEffect
        val margin = with(density) { DesignTokens.ContentPadding.roundToPx() }
        val scroll = scrollState.value
        val target = when {
            bounds.first - margin < scroll -> bounds.first - margin
            bounds.last + margin > scroll + viewportWidth -> bounds.last + margin - viewportWidth
            else -> return@LaunchedEffect
        }.coerceIn(0, scrollState.maxValue)
        if (target == scroll) return@LaunchedEffect
        programmaticScroll = true
        try {
            if (GlassDegrade.reduceMotion) scrollState.scrollTo(target)
            else scrollState.animateScrollTo(target)
        } finally {
            programmaticScroll = false
        }
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .onSizeChanged { viewportWidth = it.width }
            .horizontalScroll(scrollState)
            .padding(horizontal = DesignTokens.ContentPadding, vertical = DesignTokens.CapsuleRowVerticalPadding),
        horizontalArrangement = Arrangement.spacedBy(DesignTokens.CapsuleRowItemGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onSearch != null) {
            FilterChip(backdrop = backdrop, selected = false, onClick = onSearch) {
                Icon(
                    imageVector = MiuixIcons.Search,
                    contentDescription = null,
                    tint = MiuixTheme.colorScheme.onSurface,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "搜索",
                    fontSize = 14.sp,
                    color = MiuixTheme.colorScheme.onSurface,
                )
            }
        }
        labels.forEach { label ->
            val selected = label == selectedLabel
            FilterChip(
                backdrop = backdrop,
                selected = selected,
                onClick = { onSelect(label) },
                modifier = Modifier.onGloballyPositioned { coords ->
                    val start = coords.positionInParent().x.roundToInt()
                    chipBounds[label] = start..(start + coords.size.width)
                },
            ) {
                Text(
                    text = label,
                    fontSize = 14.sp,
                    fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                    color = if (selected) Color.White else MiuixTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

/**
 * Shared floating liquid glass bottom reply capsule shell (ThreadPage & SubPostsPage).
 * Detached from screen edges: 16dp horizontal margin, 16dp bottom gap above navigationBars,
 * 52dp height, full pill shape, real Kyant liquid glass when [backdrop] is provided.
 * Must be rendered as a sibling overlay OUTSIDE the content recording tree (sampling red line §6.2).
 */
@Composable
fun FloatingReplyCapsuleBar(
    backdrop: LayerBackdrop?,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    val dark = isDarkSurface()
    val activeBackdrop = if (GlassPrefs.glassEnabled) backdrop else null
    val capsuleShape = RoundedCornerShape(percent = 50)
    val shadowColor = Color.Black.copy(alpha = if (dark) 0.30f else 0.12f)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(
                start = DesignTokens.ContentPadding,
                end = DesignTokens.ContentPadding,
                bottom = DesignTokens.DockBottomGap,
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(DesignTokens.ReplyCapsuleHeight)
                .shadow(
                    elevation = 10.dp,
                    shape = capsuleShape,
                    clip = false,
                    ambientColor = shadowColor,
                    spotColor = shadowColor,
                )
                .then(
                    if (activeBackdrop != null) {
                        Modifier
                            .liquidGlass(activeBackdrop, capsuleShape, liquidGlassTint())
                            .border(1.dp, DesignTokens.glassBorder(dark), capsuleShape)
                    } else {
                        Modifier
                            .background(DesignTokens.cardSurface(dark), capsuleShape)
                            .border(1.dp, DesignTokens.cardBorder(dark), capsuleShape)
                    },
                )
                .clip(capsuleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .then(modifier)
                .padding(horizontal = DesignTokens.ReplyCapsuleInnerHorizontalPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DesignTokens.ActionButtonGap),
            content = content,
        )
    }
}

/** Back-to-top circular glass button (§4.5 / §4.8): 44dp, appears after scrolling >1.5 screens. */
@Composable
fun BackToTopGlassButton(
    visible: Boolean,
    backdrop: LayerBackdrop?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val imeVisible = WindowInsets.ime.getBottom(density) > 0
    val show = visible && !imeVisible && GlassHelp.current == null && GlassDialogRegistry.current == null
    AnimatedVisibility(
        visible = show,
        enter = if (GlassDegrade.reduceMotion) fadeIn() else fadeIn() + scaleIn(initialScale = 0.88f),
        exit = if (GlassDegrade.reduceMotion) fadeOut() else fadeOut() + scaleOut(targetScale = 0.88f),
        modifier = modifier,
    ) {
        val dark = isDarkSurface()
        GlassActionButton(
            backdrop = backdrop,
            onClick = onClick,
            size = DesignTokens.CompactFloatSize,
            borderColor = DesignTokens.glassBorder(dark),
        ) {
            Text(
                text = "↑",
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                color = MiuixTheme.colorScheme.onSurface,
            )
        }
    }
}
