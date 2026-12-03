package com.expensetracker.app.ui.components.glass

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.expensetracker.app.ui.theme.AppType
import com.expensetracker.app.ui.theme.GlassColors
import com.expensetracker.app.ui.theme.LocalGlass

// ─────────────────────────────────────────────────────────────────────────────
// Material
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Regular = the design's "glass-surface" (cards, rows, chips, bars).
 * Soft = "glass-subtle" (recessed wells: segmented-control track, icon tiles).
 */
enum class GlassLevel { Regular, Soft }

/**
 * Frosted stone glass: 155° translucent fill, 1dp light border, a bright top edge (inset
 * highlight) and a soft drop shadow. The backdrop is already blurred, so no runtime blur.
 */
fun Modifier.glass(
    g: GlassColors,
    shape: Shape,
    level: GlassLevel = GlassLevel.Regular,
    elevated: Boolean = false,
): Modifier {
    var m = this
    if (level == GlassLevel.Regular) {
        // Platform elevation shadows assume an opaque caster and leave a light "hole" under
        // translucent glass, so draw our own, clipped to *outside* the shape.
        val strength = when {
            elevated -> if (g.isDark) 0.42f else 0.14f
            else -> if (g.isDark) 0.26f else 0.07f
        }
        m = m.softShadow(shape, g.shadow, strength, if (elevated) 22.dp else 14.dp)
    }
    m = m.clip(shape)
    return when (level) {
        GlassLevel.Regular -> m
            .background(g.glassBrush)
            .topHighlight(g)
            .border(1.dp, g.borderBrush, shape)
        GlassLevel.Soft -> m.background(g.softFill).border(1.dp, g.softBorder, shape)
    }
}

/** The 1px inset light line along a glass surface's top edge. */
private fun Modifier.topHighlight(g: GlassColors): Modifier = this.drawWithContent {
    drawContent()
    drawRect(
        Brush.verticalGradient(
            listOf(Color.White.copy(alpha = if (g.isDark) 0.16f else 0.6f), Color.Transparent),
            endY = 2.dp.toPx()
        )
    )
}

/**
 * Soft drop shadow for translucent surfaces: stacked outline strokes (cached path) drawn only
 * outside [shape], nudged down for a top-light feel. Never shows through the glass.
 */
fun Modifier.softShadow(shape: Shape, color: Color, strength: Float, spread: Dp = 18.dp): Modifier =
    this.drawWithCache {
        val outline = shape.createOutline(size, layoutDirection, this)
        val path = androidx.compose.ui.graphics.Path().apply { addOutline(outline) }
        val spreadPx = spread.toPx()
        val steps = 6
        val dy = spreadPx * 0.45f
        onDrawBehind {
            clipPath(path, clipOp = androidx.compose.ui.graphics.ClipOp.Difference) {
                translate(top = dy) {
                    for (i in steps downTo 1) {
                        val w = spreadPx * 2f * i / steps
                        drawPath(
                            path,
                            color = color.copy(alpha = strength / steps),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = w)
                        )
                    }
                }
            }
        }
    }

/** Container card (design "card-outlined"): radius 20, padding 20. */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(GlassDims.CardRadius),
    level: GlassLevel = GlassLevel.Regular,
    elevated: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(GlassDims.CardPadding),
    sheen: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val g = LocalGlass.current
    Column(
        modifier = modifier
            .glass(g, shape, level, elevated)
            .padding(contentPadding),
        content = content
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// Buttons
// ─────────────────────────────────────────────────────────────────────────────

/** Solid primary surface with a quick press-scale (design: 120ms state change). */
@Composable
private fun PrimarySurface(
    shape: Shape,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = LocalGlass.current.primary,
    contentDescription: String? = null,
    shadow: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val g = LocalGlass.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale = animateFloatAsState(
        if (pressed && enabled) 0.96f else 1f,
        spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium),
        label = "primaryPress"
    )
    Box(
        modifier = modifier
            .then(if (shadow) Modifier.softShadow(shape, g.shadow, if (g.isDark) 0.45f else 0.18f, 12.dp) else Modifier)
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
                alpha = if (enabled) 1f else 0.45f
            }
            .clip(shape)
            .background(color)
            .clickable(
                interactionSource = interaction,
                indication = ripple(color = g.onPrimary),
                enabled = enabled,
                role = Role.Button,
                onClickLabel = contentDescription,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center,
        content = content
    )
}

/** Primary call-to-action (design: h52, radius 14, solid primary, label-lg). */
@Composable
fun LiquidButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    height: Dp = GlassDims.ButtonHeight,
) {
    val g = LocalGlass.current
    PrimarySurface(
        shape = RoundedCornerShape(GlassDims.FieldRadius),
        enabled = enabled && !loading,
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        if (loading) {
            CircularProgressIndicator(modifier = Modifier.size(22.dp), color = g.onPrimary, strokeWidth = 2.5.dp)
        } else {
            Text(text, color = g.onPrimary, style = AppType.labelLg)
        }
    }
}

/**
 * Secondary / tonal / destructive buttons from the design (h48 radius 14).
 *  - Tonal: primaryContainer fill (e.g. "Change period filter").
 *  - Outline: glass surface with border (e.g. "Cancel" in sheets).
 *  - Danger: solid danger fill (destructive confirm).
 *  - Text: no fill (dialog "Cancel").
 */
enum class ButtonStyle { Tonal, Outline, Danger, Text }

@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: ButtonStyle = ButtonStyle.Tonal,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    height: Dp = 48.dp,
    contentColor: Color? = null,
) {
    val g = LocalGlass.current
    val shape = RoundedCornerShape(GlassDims.FieldRadius)
    val fg = contentColor ?: when (style) {
        ButtonStyle.Tonal -> g.textPrimary
        ButtonStyle.Outline -> g.textPrimary
        ButtonStyle.Danger -> g.onDanger
        ButtonStyle.Text -> g.textPrimary
    }
    val base = modifier
        .heightIn(min = height)
        .then(if (style == ButtonStyle.Outline) Modifier.glass(g, shape) else Modifier.clip(shape))
        .then(
            when (style) {
                ButtonStyle.Tonal -> Modifier.background(g.primaryContainer)
                ButtonStyle.Danger -> Modifier.background(g.danger)
                else -> Modifier
            }
        )
        .bounceClick(enabled = enabled, pressedScale = 0.97f, onClick = onClick)
        .graphicsLayer { alpha = if (enabled) 1f else 0.45f }
        .padding(horizontal = 16.dp)
    Row(
        modifier = base,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
    ) {
        if (icon != null) Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(20.dp))
        Text(text, color = fg, style = AppType.labelLg, maxLines = 1)
    }
}

/** Round primary action (dock Add, screen FABs): solid primary circle with a soft shadow. */
@Composable
fun GlowFab(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 52.dp,
) {
    val g = LocalGlass.current
    PrimarySurface(
        shape = CircleShape,
        enabled = true,
        onClick = onClick,
        modifier = modifier.size(size),
        contentDescription = contentDescription,
        shadow = true,
    ) {
        Icon(icon, contentDescription = contentDescription, tint = g.onPrimary, modifier = Modifier.size(size * 0.5f))
    }
}

/** Kept for call-site compatibility: the redesign has no decorative sheen. */
@Composable
fun Modifier.glassSheen(periodMillis: Int = 6000, delayMillis: Int = 1200): Modifier = this

/**
 * 44dp round icon button. [level] Soft = recessed well (default), Regular = glass surface
 * (e.g. the home "Settings" button). Pass `level = null`-like behaviour via [plain] for the
 * borderless back/close buttons used in headers and sheets.
 */
@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = GlassDims.IconButton,
    tint: Color? = null,
    level: GlassLevel = GlassLevel.Soft,
    plain: Boolean = false,
) {
    val g = LocalGlass.current
    Box(
        modifier = modifier
            .size(size)
            .then(if (plain) Modifier.clip(CircleShape) else Modifier.glass(g, CircleShape, level))
            .bounceClick(onClickLabel = contentDescription, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint ?: g.textPrimary, modifier = Modifier.size(24.dp))
    }
}

/**
 * Pill chip (design "chip-filter", h36). Unselected: glass surface. Selected: tinted with
 * [tint] (category colour: tint fill + coloured border + check) or primary container.
 */
@Composable
fun GlassChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color? = null,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    height: Dp = GlassDims.ChipHeight,
    showCheck: Boolean = tint != null,
) {
    val g = LocalGlass.current
    val shape = RoundedCornerShape(50)
    val selBg = if (tint != null) g.categoryTint(tint) else g.primaryContainer
    val selBorder = tint ?: g.primary.copy(alpha = 0.6f)
    val bg by animateColorAsState(if (selected) selBg else Color.Transparent, tween(120), label = "chipBg")
    val textColor = if (!enabled) g.textTertiary else g.textPrimary
    Row(
        modifier = modifier
            .heightIn(min = height)
            .then(if (selected) Modifier.clip(shape) else Modifier.glass(g, shape))
            .background(bg)
            .then(if (selected) Modifier.border(1.dp, selBorder, shape) else Modifier)
            .bounceClick(enabled = enabled, pressedScale = 0.95f, onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        leading?.invoke()
        Text(
            text = text,
            color = textColor,
            style = if (tint != null) AppType.labelMd else AppType.labelLg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (selected && showCheck) {
            Icon(Icons.Rounded.Check, contentDescription = null, tint = tint ?: g.textPrimary, modifier = Modifier.size(16.dp))
        }
        trailing?.invoke()
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Structure
// ─────────────────────────────────────────────────────────────────────────────

/** Contextual header (design): borderless back arrow + title-lg title. */
@Composable
fun GlassTopBar(
    title: String,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    titleTrailing: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val g = LocalGlass.current
    // Same centred column as AdaptiveContent, so the bar lines up with the cards on tablets.
    Box(modifier = modifier.fillMaxWidth().statusBarsPadding(), contentAlignment = Alignment.TopCenter) {
        Row(
            modifier = Modifier
                .widthIn(max = GlassDims.MaxContentWidth)
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .padding(horizontal = GlassDims.Gutter, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (onBack != null) {
                GlassIconButton(
                    Icons.AutoMirrored.Rounded.ArrowBack, "Back", onBack,
                    modifier = Modifier.offset(x = (-8).dp), plain = true
                )
            }
            Row(
                modifier = Modifier
                    .weight(1f)
                    .offset(x = if (onBack != null) (-8).dp else 0.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    title,
                    color = g.textPrimary,
                    style = AppType.titleLg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                titleTrailing?.invoke()
            }
            actions()
        }
    }
}

/** Section label (design "section-label"): 13sp SemiBold, sentence case, muted. */
@Composable
fun SectionLabel(
    text: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    val g = LocalGlass.current
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text,
            color = g.textSecondary,
            style = AppType.sectionLabel,
            modifier = Modifier.weight(1f)
        )
        trailing?.invoke()
    }
}

/** Category emoji tile (design: 36dp, radius 12, cat tint fill, cat colour @40% border). */
@Composable
fun CategoryBadge(
    emoji: String,
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
) {
    val g = LocalGlass.current
    val shape = RoundedCornerShape(size / 3)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(g.categoryTint(color))
            .border(1.dp, color.copy(alpha = 0.40f), shape),
        contentAlignment = Alignment.Center
    ) {
        Text(emoji, fontSize = (size.value * 0.44f).sp)
    }
}

/** Profile photo (or initial) with a hairline outline. */
@Composable
fun GradientAvatar(
    name: String,
    photoUrl: String?,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
) {
    val g = LocalGlass.current
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(g.primaryContainer)
            .border(1.dp, g.softBorder, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (photoUrl != null) {
            AsyncImage(
                model = photoUrl,
                contentDescription = "Profile photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().clip(CircleShape)
            )
        } else {
            Text(
                name.firstOrNull()?.uppercase() ?: "U",
                color = g.textPrimary,
                style = AppType.titleMd,
                fontSize = (size.value * 0.4f).sp
            )
        }
    }
}

/**
 * Empty-state card (design): 56dp recessed icon circle, title-md title, muted body, optional
 * tonal action button.
 */
@Composable
fun GlassEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val g = LocalGlass.current
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(vertical = 32.dp, horizontal = 20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .glass(g, CircleShape, GlassLevel.Soft),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = g.textSecondary, modifier = Modifier.size(28.dp))
            }
            Column(
                modifier = Modifier.widthIn(max = 280.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(title, color = g.textPrimary, style = AppType.titleMd, textAlign = TextAlign.Center)
                if (subtitle != null) {
                    Text(subtitle, color = g.textSecondary, style = AppType.body, textAlign = TextAlign.Center)
                }
            }
            if (actionText != null && onAction != null) {
                AppButton(actionText, onAction, style = ButtonStyle.Tonal)
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Inputs & dialogs
// ─────────────────────────────────────────────────────────────────────────────

/** Text-field colours (design: h48, radius 14, background-coloured well, outline border). */
@Composable
fun glassFieldColors(): TextFieldColors {
    val g = LocalGlass.current
    val fill = if (g.isDark) Color(0xFF1C1917).copy(alpha = 0.55f) else Color.White.copy(alpha = 0.85f)
    val outline = if (g.isDark) Color(0xFF78716C) else Color(0xFFD6D3D1)
    return OutlinedTextFieldDefaults.colors(
        focusedContainerColor = fill,
        unfocusedContainerColor = fill,
        disabledContainerColor = fill,
        errorContainerColor = fill,
        focusedBorderColor = g.primary,
        unfocusedBorderColor = outline,
        disabledBorderColor = outline,
        errorBorderColor = g.danger,
        focusedTextColor = g.textPrimary,
        unfocusedTextColor = g.textPrimary,
        disabledTextColor = g.textPrimary,
        cursorColor = g.primary,
        focusedLabelColor = g.textPrimary,
        unfocusedLabelColor = g.textSecondary,
        disabledLabelColor = g.textSecondary,
        errorLabelColor = g.danger,
        focusedPlaceholderColor = g.textTertiary,
        unfocusedPlaceholderColor = g.textTertiary,
        focusedLeadingIconColor = g.textSecondary,
        unfocusedLeadingIconColor = g.textSecondary,
        focusedTrailingIconColor = g.textSecondary,
        unfocusedTrailingIconColor = g.textSecondary,
        disabledTrailingIconColor = g.textSecondary,
        focusedPrefixColor = g.textSecondary,
        unfocusedPrefixColor = g.textSecondary,
        errorSupportingTextColor = g.danger,
    )
}

/** Shape for text fields (pass to OutlinedTextField `shape`). */
val FieldShape = RoundedCornerShape(GlassDims.FieldRadius)

/**
 * Confirmation dialog (design "alertdialog"): glass card radius 20 on a dim scrim, title-lg
 * title, muted body, right-aligned Cancel (text) + confirm (solid; danger fill if destructive).
 */
@Composable
fun GlassAlertDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    dismissText: String = "Cancel",
    destructive: Boolean = false,
) {
    val g = LocalGlass.current
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .widthIn(max = GlassDims.MaxFormWidth)
                .fillMaxWidth()
                .clip(RoundedCornerShape(GlassDims.CardRadius))
                .background(g.dialog)
                .background(g.glassBrush)
                .border(1.dp, g.borderBrush, RoundedCornerShape(GlassDims.CardRadius))
                .padding(GlassDims.CardPadding),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, color = g.textPrimary, style = AppType.titleLg)
                Text(message, color = g.textSecondary, style = AppType.body)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
            ) {
                AppButton(dismissText, onDismiss, style = ButtonStyle.Text, height = 44.dp)
                if (destructive) {
                    AppButton(confirmText, onConfirm, style = ButtonStyle.Danger, height = 44.dp)
                } else {
                    PrimarySurface(
                        shape = RoundedCornerShape(GlassDims.FieldRadius),
                        enabled = true,
                        onClick = onConfirm,
                        modifier = Modifier.heightIn(min = 44.dp)
                    ) {
                        Text(
                            confirmText, color = g.onPrimary, style = AppType.labelLg,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }
                }
            }
        }
    }
}

/** A soft glass border stroke for custom shapes. */
@Composable
fun glassBorder(): BorderStroke = BorderStroke(1.dp, LocalGlass.current.softBorder)

/** Fixed-width spacer helper for Rows. */
@Composable
fun HSpace(width: Dp) = Spacer(Modifier.width(width))

