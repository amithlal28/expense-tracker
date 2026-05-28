package com.expensetracker.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.expensetracker.app.ui.theme.TextPrimary
import com.expensetracker.app.ui.theme.TextSecondary
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.PointerEventPass

data class DonutSegment(
    val label: String,
    val value: Float,
    val color: Color
)

@Composable
fun DonutChart(
    segments: List<DonutSegment>,
    totalAmountText: String,
    modifier: Modifier = Modifier,
    size: Dp = 220.dp,
    strokeWidth: Dp = 28.dp,
    gapAngle: Float = 3f,
    isDarkTheme: Boolean = false,
    formatAmount: (Float) -> String = { "₹${it.toInt()}" }
) {
    val emptyColor = MaterialTheme.colorScheme.surfaceVariant
    val textColor1 = if (isDarkTheme) TextPrimary else MaterialTheme.colorScheme.onSurface
    val textColor2 = if (isDarkTheme) TextSecondary else MaterialTheme.colorScheme.onSurfaceVariant
    var touchedSegment by remember { mutableStateOf<DonutSegment?>(null) }

    val total = segments.sumOf { it.value.toDouble() }.toFloat()
    
    // We animate the relative proportion of each segment
    val animatedProportions = segments.map { segment ->
        val targetProportion = if (total == 0f) 0f else segment.value / total
        val animatedProportion by animateFloatAsState(
            targetValue = targetProportion,
            animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
            label = "segment_${segment.label}"
        )
        segment to animatedProportion
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier
            .size(size)
            .pointerInput(segments) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Main)
                        val change = event.changes.firstOrNull()
                        if (change != null) {
                            if (change.pressed) {
                                val position = change.position
                                val center = Offset(this.size.width / 2f, this.size.height / 2f)
                                val dx = position.x - center.x
                                val dy = position.y - center.y
                                val distance = Math.hypot(dx.toDouble(), dy.toDouble()).toFloat()
                                val radius = (this.size.width - strokeWidth.toPx()) / 2f
                                val halfStroke = strokeWidth.toPx() / 2f
                                
                                if (distance in (radius - halfStroke - 30f)..(radius + halfStroke + 30f)) {
                                    val angle = (Math.atan2(dy.toDouble(), dx.toDouble()) * 180 / Math.PI).toFloat()
                                    val normalizedTouchAngle = (angle + 450f) % 360f // Adjust so top is 0
                                    
                                    val activeSegmentsCount = segments.count { it.value > 0f }
                                    val totalGapAngle = gapAngle * activeSegmentsCount
                                    val availableSweep = 360f - totalGapAngle
                                    
                                    var currentAngle = 0f
                                    var found = false
                                    for (segment in segments) {
                                        val targetProportion = if (total == 0f) 0f else segment.value / total
                                        val sweepAngle = targetProportion * availableSweep
                                        if (sweepAngle > 0f) {
                                            if (normalizedTouchAngle in currentAngle..(currentAngle + sweepAngle)) {
                                                touchedSegment = segment
                                                found = true
                                                break
                                            }
                                            currentAngle += sweepAngle + gapAngle
                                        }
                                    }
                                    if (!found) touchedSegment = null
                                } else {
                                    touchedSegment = null
                                }
                            } else {
                                touchedSegment = null
                            }
                        }
                    }
                }
            }
        ) {
            val canvasSize = this.size.minDimension
            val strokePx = strokeWidth.toPx()
            val radius = (canvasSize - strokePx) / 2
            val topLeft = Offset(
                (this.size.width - canvasSize + strokePx) / 2,
                (this.size.height - canvasSize + strokePx) / 2
            )
            val arcSize = Size(radius * 2, radius * 2)

            if (segments.isEmpty() || total == 0f) {
                // Draw empty state ring
                drawArc(
                    color = emptyColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
                return@Canvas
            }

            val activeSegmentsCount = segments.count { it.value > 0f }
            val totalGapAngle = gapAngle * activeSegmentsCount
            val availableSweep = 360f - totalGapAngle

            var currentStartAngle = -90f // Start from top

            animatedProportions.forEach { (segment, prop) ->
                val sweepAngle = prop * availableSweep

                if (sweepAngle > 0f) {
                    drawArc(
                        color = segment.color,
                        startAngle = currentStartAngle,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )
                    currentStartAngle += sweepAngle + gapAngle
                }
            }
        }

        // Center text
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (touchedSegment != null) {
                Text(
                    text = formatAmount(touchedSegment!!.value),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = touchedSegment!!.color,
                    fontSize = 26.sp
                )
                Text(
                    text = touchedSegment!!.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = textColor2,
                    fontWeight = FontWeight.Normal
                )
            } else {
                Text(
                    text = totalAmountText,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = textColor1,
                    fontSize = 26.sp
                )
                Text(
                    text = "Total Spent",
                    style = MaterialTheme.typography.labelMedium,
                    color = textColor2,
                    fontWeight = FontWeight.Normal
                )
            }
        }
    }
}
