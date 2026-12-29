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

    // Non-sampled frosted glass surface for cross-window dialogs where backdrop sampling is unreachable (§6.2)
    val FrostedGlassSurfaceLight = Color(0xFFF5F5F7).copy(alpha = 0.88f)
    val FrostedGlassSurfaceDark = Color(0xFF1C1C1E).copy(alpha = 0.88f)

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

    /**
     * Standalone FAB bottom clearance above navigationBars when rendered outside Material Scaffold:
     * With floating capsule row: CapsuleRowGap (12) + CapsuleRowTotalHeight (48) + CapsuleRowGap (12) = 72dp.
     * Without capsule row: ScaffoldFabMargin (16dp).
     */
    val ForumFabBottomAboveCapsuleRow = CapsuleRowGap + CapsuleRowTotalHeight + CapsuleRowGap
    val ForumFabBottomPlain = ScaffoldFabMargin

    // ── Top bar layout & non-sticky tab header tokens (§1 / §6.6 / §6.10) ───────
    /** MainPage 4-tab large-title header height below statusBars: 68dp */
    val MainTopBarHeight = 68.dp
    /**
     * Horizontal safety padding for centered SubpageTopBar title so it never overlaps
     * the left back button or right action button:
     * ContentPadding (16) + TopBarCircleButtonSize (48) + ActionButtonGap (8) = 72dp.
     */
    // 48dp = TopBarCircleButtonSize (declared below; object init order forbids referencing it here)
    val TopBarTitleHorizontalPadding = ContentPadding + 48.dp + ActionButtonGap
    /** Vertical gap below non-sticky filter-chip tab rows (Explore / Notifications / History / Search): 8dp */
    val TabChipsRowBottomGap = 8.dp
    /** Total height of a non-sticky filter-chip tab row: CapsuleRowHeight (36) + TabChipsRowBottomGap (8) = 44dp */
    val TabChipsRowHeight = CapsuleRowHeight + TabChipsRowBottomGap

    // ── Reply capsule & floating overlay bottom clearances (§4.3 / §6.10) ──────
    /** Floating reply capsule height (ThreadPage & SubPostsPage): 52dp */
    val ReplyCapsuleHeight = 52.dp
    val ReplyCapsuleInnerHorizontalPadding = 12.dp
    val ReplyCapsuleActionHorizontalPadding = 8.dp
    /** Breathing clearance between last list item and top edge of floating reply capsule: 24dp */
    val ReplyCapsuleBreathingGap = 24.dp
    /**
     * List bottom contentPadding (above navigationBars inset) to clear floating reply capsule:
     * ReplyCapsuleHeight (52) + DockBottomGap (16) + ReplyCapsuleBreathingGap (24) = 92dp
     */
    val ReplyCapsuleBottomPadding = ReplyCapsuleHeight + DockBottomGap + ReplyCapsuleBreathingGap

    /**
     * Forum list bottom contentPadding (above navigationBars inset) to clear FloatingFilterChips:
     * CapsuleRowGap (12) + CapsuleRowTotalHeight (48) + NoDockBottomPadding (24) = 84dp
     */
    val ForumCapsuleRowBottomPadding = CapsuleRowGap + CapsuleRowTotalHeight + NoDockBottomPadding

    /** Minimum air gap between pull-up LoadMore indicator pill and any bottom floating overlay: 12dp */
    val LoadMoreIndicatorGap = 12.dp
    /** Additional upward pull travel for lifted LoadMore indicator during drag/loading: 24dp */
    val LoadMoreIndicatorPullTravel = 24.dp
    /**
     * LoadMore indicator bottom clearance above floating reply capsule (above navigationBars inset):
     * DockBottomGap (16) + ReplyCapsuleHeight (52) + LoadMoreIndicatorGap (12) = 80dp
     */
    val LoadMoreIndicatorBottomAboveReplyCapsule = DockBottomGap + ReplyCapsuleHeight + LoadMoreIndicatorGap
    /**
     * LoadMore indicator bottom clearance above forum floating filter capsule row (above navigationBars inset):
     * CapsuleRowGap (12) + CapsuleRowTotalHeight (48) + LoadMoreIndicatorGap (12) = 72dp
     */
    val LoadMoreIndicatorBottomAboveCapsuleRow = CapsuleRowGap + CapsuleRowTotalHeight + LoadMoreIndicatorGap
    /**
     * LoadMore indicator bottom clearance above MainPage floating glass dock (above navigationBars inset):
     * DockBottomGap (16) + DockHeight (68) + LoadMoreIndicatorGap (12) = 96dp
     */
    val LoadMoreIndicatorBottomAboveFloatingDock = DockBottomGap + DockHeight + LoadMoreIndicatorGap
    /**
     * LoadMore indicator bottom clearance above standard Miuix NavigationBar (above navigationBars inset):
     * StandardNavBarBottomPadding (64 + 12) = 76dp
     */
    val LoadMoreIndicatorBottomAboveStandardNavBar = StandardNavBarBottomPadding

    /** Floating reply editor top safety margin and bottom gap above IME / navigationBars */
    val ReplyOverlayTopGap = 24.dp
    val ReplyOverlayBottomGap = 12.dp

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

    // ── Settings page tokens (§2 / §4.1 / §4.3 / §7.3) ──────────────────────────
    /** Hairline divider thickness inside solid Miuix settings cards */
    val SettingsDividerHeight = 0.5.dp
    /**
     * Group title top padding inside a spacedBy(CardGap) settings column:
     * CardGap (12dp) + SettingsSectionTopPadding (4dp) = 16dp (exact §2 range 16–24dp).
     */
    val SettingsSectionTopPadding = 4.dp
    /** Disabled settings row foreground opacity (§4.3) */
    const val SettingsDisabledAlpha = 0.45f
    /** Destructive / danger action text color (§4 / §6.1 / §7.3) */
    val SettingsDangerRed = Color(0xFFFF3B30)
    /** Circular color swatch diameter on AppThemePage */
    val ThemeSwatchSize = 36.dp
    /**
     * BlockListPage list bottom clearance (above navigationBars inset) above dual 48dp capsule buttons:
     * DockBottomGap (16) + PrimaryButtonHeight (48) + NoDockBottomPadding (24) = 88dp
     */
    val BlockListBottomBarClearance = DockBottomGap + PrimaryButtonHeight + NoDockBottomPadding

    // ── Progressive top bar blur (§4.6) ─────────────────────────────────────────
    val TopBarBlurRadius = 24.dp
    const val TopBarBlurTintAlpha = 0.7f

    // ── About page (§4.9 / §8) ──────────────────────────────────────────────────
    val AboutIconPanelSize = 92.dp
    val AboutIconPanelCornerRadius = 22.dp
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
    fun frostedGlassSurface(dark: Boolean): Color = if (dark) FrostedGlassSurfaceDark else FrostedGlassSurfaceLight

    @Composable
    fun pillTint(dark: Boolean): Color = if (dark) PillTintDark else PillTintLight

    @Composable
    fun pillFallback(dark: Boolean): Color = if (dark) PillFallbackDark else PillFallbackLight

    @Composable
    fun glassBorder(dark: Boolean): Color = if (dark) GlassBorderDark else GlassBorderLight

    @Composable
    fun cardBorder(dark: Boolean): Color = if (dark) CardBorderDark else CardBorderLight
}
