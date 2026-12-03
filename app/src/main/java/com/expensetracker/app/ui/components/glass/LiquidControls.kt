package com.expensetracker.app.ui.components.glass

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.expensetracker.app.ui.theme.LocalGlass
import com.expensetracker.app.ui.theme.LocalReduceMotion
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/**
 * Segmented control (design "tabs-horizontal"): a recessed well with a raised pill that slides
 * between options. Selected label: AppType.labelMd + g.textPrimary; others AppType.caption +
 * g.textSecondary. Segmented control whose pill slides between options with a springy overshoot.
 * The pill position is applied in the layout phase via offset {}, so sliding costs no
 * recomposition. [selectedIndex] = -1 hides the pill (e.g. while searching).
 */
@Composable
fun <T> LiquidSegmentedControl(
    items: List<T>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 36.dp,
    itemContent: @Composable (item: T, selected: Boolean) -> Unit,
) {
    val g = LocalGlass.current
    val density = LocalDensity.current
    val pad = 4.dp
    var widthPx by remember { mutableIntStateOf(0) }
    val position = animateFloatAsState(
        targetValue = selectedIndex.coerceAtLeast(0).toFloat(),
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 520f),
        label = "segPos"
    )
    val visible = animateFloatAsState(if (selectedIndex >= 0) 1f else 0f, tween(220), label = "segVis")
    val shape = RoundedCornerShape(50)
    val count = items.size.coerceAtLeast(1)

    Box(
        modifier = modifier
            .height(height)
            .glass(g, shape, GlassLevel.Soft)
            .onSizeChanged { widthPx = it.width }
            .padding(pad)
    ) {
        if (widthPx > 0) {
            val padPx = with(density) { pad.toPx() }
            val segPx = (widthPx - padPx * 2) / count
            val segDp = with(density) { segPx.toDp() }
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(segDp)
                    .offset { IntOffset((position.value * segPx).roundToInt(), 0) }
                    .graphicsLayer { alpha = visible.value }
                    // Raised glass pill inside the recessed well (design: selected tab =
                    // glass-surface + shadow-sm). Selected content should use g.textPrimary.
                    .shadow(2.dp, shape, clip = false, ambientColor = g.shadow, spotColor = g.shadow)
                    .clip(shape)
                    .background(g.selectedFill)
                    .border(1.dp, g.softBorder, shape)
            )
        }
        Row(Modifier.fillMaxSize()) {
            items.forEachIndexed { index, item ->
                val isSelected = index == selectedIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(shape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onSelect(index) }
                        .semantics {
                            role = Role.Tab
                            selected = isSelected
                        },
                    contentAlignment = Alignment.Center
                ) {
                    itemContent(item, isSelected)
                }
            }
        }
    }
}

/** Circular progress ring with a brand sweep gradient that draws itself in. */
@Composable
fun GradientRing(
    progress: Float,
    colors: List<Color>,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 8.dp,
    trackColor: Color = LocalGlass.current.track,
    startDelayMillis: Long = 150,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val reduce = LocalReduceMotion.current
    val target = progress.coerceIn(0f, 1f)
    val anim = remember { Animatable(if (reduce) target else 0f) }
    LaunchedEffect(target) {
        if (reduce) anim.snapTo(target)
        else {
            if (anim.value == 0f) delay(startDelayMillis)
            anim.animateTo(target, tween(1400, easing = EaseOutCubic))
        }
    }
    val stops = if (colors.size >= 2) colors + colors.first() else listOf(colors.first(), colors.first())
    Box(
        modifier = modifier.drawWithCache {
            val stroke = strokeWidth.toPx()
            val inset = stroke / 2f
            val arcSize = Size(size.width - stroke, size.height - stroke)
            val brush = Brush.sweepGradient(stops, Offset(size.width / 2f, size.height / 2f))
            onDrawBehind {
                drawArc(trackColor, 0f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(stroke))
                val sweep = 360f * anim.value
                if (sweep > 0.5f) {
                    rotate(-90f) {
                        drawArc(brush, 0f, sweep, false, Offset(inset, inset), arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
                    }
                }
            }
        },
        contentAlignment = Alignment.Center,
        content = content
    )
}

/** Rounded progress bar that fills from the left with a gradient. */
@Composable
fun LiquidProgressBar(
    fraction: Float,
    colors: List<Color>,
    modifier: Modifier = Modifier,
    height: Dp = 6.dp,
    trackColor: Color = LocalGlass.current.track,
    startDelayMillis: Long = 250,
) {
    val reduce = LocalReduceMotion.current
    val target = fraction.coerceIn(0f, 1f)
    val anim = remember { Animatable(if (reduce) target else 0f) }
    LaunchedEffect(target) {
        if (reduce) anim.snapTo(target)
        else {
            if (anim.value == 0f) delay(startDelayMillis)
            anim.animateTo(target, tween(1200, easing = EaseOutCubic))
        }
    }
    val stops = if (colors.size >= 2) colors else listOf(colors.first(), colors.first())
    Spacer(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .drawWithCache {
                val radius = CornerRadius(size.height / 2f)
                val brush = Brush.horizontalGradient(stops, 0f, size.width)
                onDrawBehind {
                    drawRoundRect(trackColor, cornerRadius = radius)
                    val w = size.width * anim.value
                    if (w > 0.5f) {
                        drawRoundRect(brush, size = Size(w.coerceAtLeast(size.height), size.height), cornerRadius = radius)
                    }
                }
            }
    )
}

/** Thin padding helper so bars align with text in cards. */
fun Modifier.barPadding(): Modifier = this.padding(vertical = 2.dp)
