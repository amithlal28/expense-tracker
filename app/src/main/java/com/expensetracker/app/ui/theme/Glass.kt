package com.expensetracker.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver

/**
 * Design tokens (Stitch "Expense Tracker" design system: warm stone glass over a soft photo).
 *
 * Every screen reads these through [LocalGlass] instead of hard-coding colours, so the light and
 * dark themes stay in step. Brushes are built once per palette (not per frame).
 *
 * Naming kept from the previous design so existing call sites compile; the accent* fields now all
 * resolve to the solid primary (white in dark, near-black in light): the design has no gradients
 * on controls.
 */
@Immutable
class GlassColors(
    val isDark: Boolean,
    // Background (used by the "Plain"/"Aurora" backdrops and behind photos while they load)
    val base: Color,
    val blob1: Color,
    val blob2: Color,
    val blob3: Color,
    val topLight: Color,
    /** Veil drawn over photo backdrops so text stays readable (top, bottom). */
    val veilTop: Color,
    val veilBottom: Color,
    // Glass material ("glass-surface": cards, rows, chips, bars)
    val glassTop: Color,
    val glassBottom: Color,
    /** "glass-subtle": recessed wells (segmented-control track, icon tiles, inputs). */
    val softFill: Color,
    val borderTop: Color,
    val borderBottom: Color,
    val softBorder: Color,
    /** Selected segment / raised pill inside a well. */
    val selectedFill: Color,
    /** Chart / progress track. */
    val track: Color,
    /** Hairline dividers inside cards (divide-y). */
    val divider: Color,
    // Opaque surfaces (sheets / dialogs sit on a scrim, so they cannot rely on the backdrop)
    val sheet: Color,
    val dialog: Color,
    val scrim: Color,
    val shadow: Color,
    // Text
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val accentText: Color,
    // Primary action colour (solid)
    val primary: Color,
    val onPrimary: Color,
    /** Tinted container for selected list rows, "Synced" badge, active view toggle. */
    val primaryContainer: Color,
    val accent: Color,
    val accentViolet: Color,
    val accentMagenta: Color,
    val onAccent: Color,
    // Status
    val success: Color,
    val warning: Color,
    val danger: Color,
    val onDanger: Color,
    val dangerSoft: Color,
) {
    val glassBrush: Brush = Brush.linearGradient(listOf(glassTop, glassBottom))
    val borderBrush: Brush = Brush.verticalGradient(listOf(borderTop, borderBottom))
    val accentBrush: Brush = Brush.linearGradient(listOf(primary, primary))
    val accentColors: List<Color> = listOf(accent, accentViolet, accentMagenta)
    val sheetBrush: Brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = if (isDark) 0.06f else 0.5f), Color.Transparent))
    val veilBrush: Brush = Brush.verticalGradient(listOf(veilTop, veilBottom))

    /** Dark, low-key tile colour for a category (the design's `cat-*-tint`). */
    fun categoryTint(color: Color): Color =
        if (isDark) color.copy(alpha = 0.22f).compositeOver(Color(0xFF1C1917))
        else color.copy(alpha = 0.16f).compositeOver(Color.White)
}

val DarkGlass = GlassColors(
    isDark = true,
    base = Color(0xFF1C1917),
    blob1 = Color(0xFFB08968).copy(alpha = 0.55f),
    blob2 = Color(0xFF6B7F8E).copy(alpha = 0.50f),
    blob3 = Color(0xFF8C6D5A).copy(alpha = 0.50f),
    topLight = Color.White.copy(alpha = 0.05f),
    veilTop = Color(0xFF12100F).copy(alpha = 0.56f),
    veilBottom = Color(0xFF12100F).copy(alpha = 0.64f),
    glassTop = Color(0xFF706A64).copy(alpha = 0.56f),
    glassBottom = Color(0xFF4A4642).copy(alpha = 0.62f),
    softFill = Color(0xFF181614).copy(alpha = 0.38f),
    borderTop = Color.White.copy(alpha = 0.40f),
    borderBottom = Color.White.copy(alpha = 0.20f),
    softBorder = Color.White.copy(alpha = 0.14f),
    selectedFill = Color(0xFF7C7670).copy(alpha = 0.80f),
    track = Color.Black.copy(alpha = 0.30f),
    divider = Color.White.copy(alpha = 0.14f),
    sheet = Color(0xFF4F4A46),
    dialog = Color(0xFF524D48),
    scrim = Color(0xFF12100F).copy(alpha = 0.62f),
    shadow = Color.Black,
    textPrimary = Color.White,
    textSecondary = Color(0xFFE7E5E4),
    textTertiary = Color(0xFFA8A29E),
    accentText = Color.White,
    primary = Color.White,
    onPrimary = Color(0xFF1C1917),
    primaryContainer = Color(0xFF57534E),
    accent = Color.White,
    accentViolet = Color.White,
    accentMagenta = Color.White,
    onAccent = Color(0xFF1C1917),
    success = Color(0xFF4ADE80),
    warning = Color(0xFFFBBF24),
    danger = Color(0xFFFECACA),
    onDanger = Color(0xFF450A0A),
    dangerSoft = Color(0xFFFCA5A5),
)

val LightGlass = GlassColors(
    isDark = false,
    base = Color(0xFFF6F7F9),
    blob1 = Color(0xFFE7D5C4).copy(alpha = 0.85f),
    blob2 = Color(0xFFCBD5E1).copy(alpha = 0.80f),
    blob3 = Color(0xFFE5D3C8).copy(alpha = 0.80f),
    topLight = Color.White.copy(alpha = 0.55f),
    veilTop = Color(0xFFF7F5F2).copy(alpha = 0.52f),
    veilBottom = Color(0xFFF7F5F2).copy(alpha = 0.66f),
    glassTop = Color.White.copy(alpha = 0.78f),
    glassBottom = Color.White.copy(alpha = 0.60f),
    softFill = Color(0xFF1C1917).copy(alpha = 0.05f),
    borderTop = Color.White,
    borderBottom = Color.White.copy(alpha = 0.55f),
    softBorder = Color(0xFF1C1917).copy(alpha = 0.10f),
    selectedFill = Color.White,
    track = Color(0xFF1C1917).copy(alpha = 0.08f),
    divider = Color(0xFF1C1917).copy(alpha = 0.08f),
    sheet = Color(0xFFF7F6F4),
    dialog = Color(0xFFFAFAF9),
    scrim = Color(0xFF1C1917).copy(alpha = 0.40f),
    shadow = Color(0xFF44403C),
    textPrimary = Color(0xFF1C1917),
    textSecondary = Color(0xFF57534E),
    textTertiary = Color(0xFF78716C),
    accentText = Color(0xFF1C1917),
    primary = Color(0xFF1C1917),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE7E5E4),
    accent = Color(0xFF1C1917),
    accentViolet = Color(0xFF1C1917),
    accentMagenta = Color(0xFF1C1917),
    onAccent = Color.White,
    success = Color(0xFF15803D),
    warning = Color(0xFFB45309),
    danger = Color(0xFFB91C1C),
    onDanger = Color.White,
    dangerSoft = Color(0xFFB91C1C),
)

val LocalGlass = staticCompositionLocalOf { DarkGlass }

/** True when the system "Remove animations" setting is on: looping/decorative motion is skipped. */
val LocalReduceMotion = staticCompositionLocalOf { false }

/** Parses a category colour stored as hex; falls back to a neutral stone. */
fun parseCategoryColor(hex: String, fallback: Color = Color(0xFFA8A29E)): Color = try {
    Color(android.graphics.Color.parseColor(hex))
} catch (e: Exception) {
    fallback
}
