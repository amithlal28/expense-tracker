package com.expensetracker.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.expensetracker.app.ui.theme.LocalGlass
import com.expensetracker.app.ui.theme.LocalReduceMotion
import kotlin.math.atan2
import kotlin.math.hypot

data class DonutSegment(
    val label: String,
    val value: Float,
    val color: Color
)

/** Ring radius as a fraction of the half-size (design: r52 in a 140 viewBox). */
private const val RADIUS_RATIO = 52f / 70f
/** Recessed track is wider than the slices (design: 18 vs 15). */
private const val TRACK_RATIO = 18f / 15f
/** Opacity of the other slices while one is focused (design: 0.28). */
private const val DIM_ALPHA = 0.28f

/**
 * Sweep angle per segment (0 for empty ones). Tiny slices are lifted to [minSweep] and the
 * rest are scaled down to compensate; the same numbers drive drawing and hit-testing.
 */
private fun computeSweeps(segments: List<DonutSegment>, gapAngle: Float, minSweep: Float): FloatArray {
    val out = FloatArray(segments.size)
    val active = segments.count { it.value > 0f }
    if (active == 0) return out
    val total = segments.sumOf { it.value.toDouble() }.toFloat()
    val gap = if (active == 1) 0f else gapAngle
    val available = 360f - gap * active
    val min = minOf(minSweep, available / active)
    val raw = segments.map { if (it.value > 0f) it.value / total * available else 0f }
    val smallCount = raw.count { it > 0f && it < min }
    val bigTotal = raw.filter { it >= min }.sum()
    val scale = if (bigTotal > 0f) (available - smallCount * min) / bigTotal else 1f
    raw.forEachIndexed { i, r ->
        out[i] = when {
            r <= 0f -> 0f
            r < min -> min
            else -> r * scale
        }
    }
    return out
}

/**
 * Category donut (design "Spending breakdown"): a recessed track with rounded-cap slices, each
 * filled with a light → base gradient of its category colour.
 *  - Intro: slices sweep open clockwise while the ring turns into place (replays on new data).
 *  - Tap a slice (or a legend row via [selectedIndex]) to focus it: the others fade to 28 %
 *    and slim down slightly. Tapping it again (or the hole) resets.
 * Every animated value is read in the draw phase only: no recomposition per frame.
 */
@Composable
fun DonutChart(
    segments: List<DonutSegment>,
    selectedIndex: Int?,
    onSelect: (Int?) -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 168.dp,
    strokeWidth: Dp = 18.dp,
    gapAngle: Float = 3f,
    contentDescription: String = "Spending by category",
    centerContent: @Composable BoxScope.() -> Unit = {},
) {
    val g = LocalGlass.current
    val reduce = LocalReduceMotion.current
    val intro = remember { Animatable(if (reduce) 1f else 0f) }
    LaunchedEffect(segments) {
        if (reduce) intro.snapTo(1f)
        else {
            intro.snapTo(0f)
            intro.animateTo(1f, tween(1100, easing = EaseOutCubic))
        }
    }
    val focus = animateFloatAsState(
        if (selectedIndex != null) 1f else 0f,
        tween(if (reduce) 0 else 240, easing = FastOutSlowInEasing),
        label = "donutFocus"
    )
    // Cross-fade between two focused slices (selected → selected) over the same 240 ms. A new
    // Animatable is created in composition for every selection, so the first frame is correct.
    val prevHolder = remember { intArrayOf(-1, -1) } // [current, previous]
    if (prevHolder[0] != (selectedIndex ?: -1)) {
        prevHolder[1] = prevHolder[0]
        prevHolder[0] = selectedIndex ?: -1
    }
    val previousIndex = prevHolder[1]
    val switch = remember(selectedIndex) { Animatable(if (reduce) 1f else 0f) }
    LaunchedEffect(switch) { switch.animateTo(1f, tween(240, easing = FastOutSlowInEasing)) }
    // Half the round cap, in degrees: arcs are shortened by this at both ends so the caps
    // land exactly on the slice boundaries.
    val capDeg = Math.toDegrees((0.5 / (RADIUS_RATIO * (size.value / 2f) / strokeWidth.value))).toFloat()
    val sweeps = remember(segments, gapAngle, capDeg) { computeSweeps(segments, gapAngle, capDeg * 2f + 1f) }
    val currentSweeps by rememberUpdatedState(sweeps)
    val currentSegments by rememberUpdatedState(segments)
    val currentSelected by rememberUpdatedState(selectedIndex)
    val currentOnSelect by rememberUpdatedState(onSelect)
    val currentPrevious by rememberUpdatedState(previousIndex)
    val currentSwitch by rememberUpdatedState(switch)
    val track = g.track

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Spacer(
            modifier = Modifier
                .matchParentSize()
                .semantics { this.contentDescription = contentDescription }
                .pointerInput(gapAngle) {
                    detectTapGestures { offset ->
                        val segs = currentSegments
                        val sw = currentSweeps
                        if (segs.none { it.value > 0f }) return@detectTapGestures
                        val stroke = strokeWidth.toPx()
                        val radius = this.size.width.coerceAtMost(this.size.height) / 2f * RADIUS_RATIO
                        val dx = offset.x - this.size.width / 2f
                        val dy = offset.y - this.size.height / 2f
                        val dist = hypot(dx, dy)
                        if (dist < radius - stroke * 1.2f || dist > radius + stroke * 1.2f) {
                            currentOnSelect(null)
                            return@detectTapGestures
                        }
                        val angle = ((Math.toDegrees(atan2(dy, dx).toDouble()).toFloat() + 90f) + 360f) % 360f
                        val active = segs.count { it.value > 0f }
                        val gap = if (active == 1) 0f else gapAngle
                        var start = 0f
                        var hit: Int? = null
                        segs.indices.forEach { i ->
                            if (sw[i] > 0f) {
                                if (angle >= start - gap / 2f && angle < start + sw[i] + gap / 2f) hit = i
                                start += sw[i] + gap
                            }
                        }
                        currentOnSelect(if (hit == currentSelected) null else hit)
                    }
                }
                .drawWithCache {
                    val stroke = strokeWidth.toPx()
                    val radius = this.size.minDimension / 2f * RADIUS_RATIO
                    val topLeft = Offset(this.size.width / 2f - radius, this.size.height / 2f - radius)
                    val arcSize = Size(radius * 2, radius * 2)
                    val segs = currentSegments
                    // Light → base gradient per category, diagonal across the ring.
                    val brushes = segs.map { s ->
                        Brush.linearGradient(
                            listOf(lerp(s.color, Color.White, 0.42f), s.color),
                            start = Offset(0f, this.size.height),
                            end = Offset(this.size.width, 0f)
                        )
                    }
                    onDrawBehind {
                        val sw = currentSweeps
                        drawCircle(track, radius = radius, center = center, style = Stroke(stroke * TRACK_RATIO))
                        if (segs.none { it.value > 0f }) return@onDrawBehind

                        val p = intro.value
                        val reveal = 360f * p
                        val f = focus.value
                        val sel = currentSelected
                        val prev = currentPrevious
                        val sp = currentSwitch.value
                        val active = segs.count { it.value > 0f }
                        val gap = if (active == 1) 0f else gapAngle

                        rotate(-90f - (1f - p) * 120f) {
                            var start = 0f
                            segs.indices.forEach { i ->
                                val sweep = sw[i]
                                if (sweep <= 0f) return@forEach
                                val visible = (reveal - start).coerceIn(0f, sweep)
                                if (visible > 0f) {
                                    // 1 = fully emphasised, 0 = fully dimmed.
                                    val emphasis = when {
                                        sel == null -> 1f
                                        i == sel -> if (prev >= 0 && prev != sel) sp else 1f
                                        i == prev && sel != prev -> 1f - sp
                                        else -> 0f
                                    }
                                    val dim = f * (1f - emphasis)
                                    val alpha = 1f - (1f - DIM_ALPHA) * dim
                                    val width = stroke * (1f - 0.2f * dim)
                                    val inset = if (active == 1) 0f else capDeg
                                    val arcStart = start + inset
                                    val arcSweep = (visible - inset * 2f).coerceAtLeast(0.01f)
                                    drawArc(
                                        brushes[i], arcStart, arcSweep, false, topLeft, arcSize,
                                        alpha = alpha,
                                        style = Stroke(width, cap = if (active == 1) StrokeCap.Butt else StrokeCap.Round)
                                    )
                                }
                                start += sweep + gap
                            }
                        }
                    }
                }
        )
        centerContent()
    }
}
