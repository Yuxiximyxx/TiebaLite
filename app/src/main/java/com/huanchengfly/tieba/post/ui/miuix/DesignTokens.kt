package com.huanchengfly.tieba.post.ui.miuix

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Design Tokens (locked per TiebaLite MIUIX + Liquid Glass specification §3 & §4).
 * Never scatter hardcoded values elsewhere; reference these constants everywhere.
 */
object DesignTokens {
    // ── Surface colors ──────────────────────────────────────────────────────────
    val SurfacePageLight = Color(0xFFF7F7F7)
    val SurfacePageDark = Color(0xFF000000)

    val SurfaceCardLight = Color(0xFFFFFFFF)
    val SurfaceCardDark = Color(0xFF242424)

    // ── Glass tint tokens ───────────────────────────────────────────────────────
    val LiquidGlassTintLight = Color(0xFFFAFAFA).copy(alpha = 0.32f)
    val LiquidGlassTintDark = Color(0xFF121212).copy(alpha = 0.32f)

    // Dock pill dark-tinted liquid glass (§4.3 exact values)
    val PillTintLight = Color(0xFF17171C).copy(alpha = 0.45f)
    val PillTintDark = Color(0xFF000000).copy(alpha = 0.30f)

    // Fallback solid pill when glass is disabled (§4.7)
    val PillFallbackLight = Color(0xFF17171C)
    val PillFallbackDark = Color(0xFF3A3A3C)

    // Clear glass scrim over bright rich media (§4.7)
    val ClearScrim = Color.Black.copy(alpha = 0.35f)

    // Dialog / floating overlay scrim — NO animation (§4.7)
    val DialogScrim = Color.Black.copy(alpha = 0.36f)

    // Fine contour border on pure black / pure white backgrounds (§4.6)
    val GlassBorderLight = Color.Black.copy(alpha = 0.08f)
    val GlassBorderDark = Color.White.copy(alpha = 0.12f)

    val CardBorderLight = Color.Black.copy(alpha = 0.07f)
    val CardBorderDark = Color.White.copy(alpha = 0.10f)

    // Highlight rim for floating三要素 (§4.5)
    val RimLightAlpha = 0.65f
    val RimSoftAlpha = 0.15f

    // ── Spacing & layout ────────────────────────────────────────────────────────
    val ContentPadding = 16.dp
    val CardGap = 12.dp
    val CardInnerPadding = 16.dp
    val CardRowGap = 10.dp
    val ActionButtonGap = 8.dp
    val GroupTitleTopPadding = 20.dp
    val GroupTitleBottomPadding = 8.dp

    // ── Bottom insets (§3 & §4.3) ───────────────────────────────────────────────
    val DockHeight = 68.dp
    val DockBottomGap = 16.dp
    val DockInnerPadding = 6.dp
    val DockPillHeight = 56.dp
    val DockBarWidth4 = 320.dp
    val DockBarWidthMax = 380.dp
    val DockIconSize = 22.dp

    /** Floating dock bottom clearance (above navigationBars inset): 68 + 16 + 28 = 112dp */
    val FloatingDockBottomPadding = 112.dp

    /** Standard Miuix NavigationBar bottom clearance (above navigationBars inset): 64 + 12 = 76dp */
    val StandardNavBarBottomPadding = 76.dp

    /** No bottom bar bottom clearance (above navigationBars inset) */
    val NoDockBottomPadding = 24.dp

    /** Floating capsule row height & gap (§4.6) */
    val CapsuleRowHeight = 36.dp
    val CapsuleRowGap = 12.dp
    val CapsuleRowHorizontalPadding = 14.dp
    val CapsuleRowItemGap = 8.dp

    /** FloatingFilterChips Row vertical padding per side (GlassUi.kt) */
    val CapsuleRowVerticalPadding = 6.dp

    /** Capsule row total height: CapsuleRowHeight 36 + 2 * CapsuleRowVerticalPadding 6 = 48dp */
    val CapsuleRowTotalHeight = CapsuleRowHeight + CapsuleRowVerticalPadding * 2

    /** Material Scaffold default FAB margin (FabSpacing), already applied around the FAB: 16dp */
    val ScaffoldFabMargin = 16.dp

    /**
     * Extra bottom padding for the forum FAB so it clears the floating capsule row.
     * Target FAB bottom edge above navigationBars = CapsuleRowGap + CapsuleRowTotalHeight + CapsuleRowGap
     *   = 12 + 48 + 12 = 72dp; minus Scaffold default margin 16dp already present => 56dp lift.
     */
    val ForumFabLiftAboveCapsuleRow = CapsuleRowGap + CapsuleRowTotalHeight + CapsuleRowGap - ScaffoldFabMargin

    // ── Radii (§3 & §4.2) ───────────────────────────────────────────────────────
    val CardCornerRadius = 16.dp
    val DialogCornerRadius = 28.dp
    val DialogButtonCornerRadius = 24.dp
    val DialogHorizontalMargin = 24.dp

    /** Concentric inner radius formula: max(0, outerRadius - inset). */
    fun concentricRadius(outer: Dp, inset: Dp): Dp = (outer - inset).coerceAtLeast(0.dp)

    // ── Touch targets & buttons (§4.8) ──────────────────────────────────────────
    val TouchTargetMin = 48.dp
    val InlineTouchTargetMin = 40.dp
    val CompactFloatSize = 44.dp
    val TopBarHeight = 56.dp
    val TopBarCircleButtonSize = 48.dp
    val TopBarIconSize = 24.dp
    val PrimaryActionWidth = 200.dp
    val PrimaryButtonHeight = 48.dp
    val SettingsRowMinHeight = 56.dp
    val FabSize = 56.dp

    // ── Section title bar (§4.1 / §4.4) ─────────────────────────────────────────
    val SectionBarWidth = 3.dp
    val SectionBarHeight = 14.dp
    val SectionBarGap = 6.dp

    // ── Progressive top bar blur (§4.6) ─────────────────────────────────────────
    val TopBarBlurRadius = 24.dp
    const val TopBarBlurTintAlpha = 0.7f

    // ── About page (§4.9) ───────────────────────────────────────────────────────
    val AboutIconPanelSize = 92.dp
    val AboutIconSize = 58.dp
    const val AuthorName = "Yuxiximyxx"
    const val ForkRepoUrl = "https://github.com/Yuxiximyxx/TiebaLite"
    const val ForkReleasesApiUrl = "https://api.github.com/repos/Yuxiximyxx/TiebaLite/releases/latest"

    @Composable
    fun pageBackground(dark: Boolean): Color = if (dark) SurfacePageDark else SurfacePageLight

    @Composable
    fun cardSurface(dark: Boolean): Color = if (dark) SurfaceCardDark else SurfaceCardLight

    @Composable
    fun glassTint(dark: Boolean): Color = if (dark) LiquidGlassTintDark else LiquidGlassTintLight

    @Composable
    fun pillTint(dark: Boolean): Color = if (dark) PillTintDark else PillTintLight

    @Composable
    fun pillFallback(dark: Boolean): Color = if (dark) PillFallbackDark else PillFallbackLight

    @Composable
    fun glassBorder(dark: Boolean): Color = if (dark) GlassBorderDark else GlassBorderLight

    @Composable
    fun cardBorder(dark: Boolean): Color = if (dark) CardBorderDark else CardBorderLight
}
