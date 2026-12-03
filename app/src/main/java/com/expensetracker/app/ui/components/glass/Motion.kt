package com.expensetracker.app.ui.components.glass

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.EaseOutQuart
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.expensetracker.app.ui.theme.LocalGlass
import com.expensetracker.app.ui.theme.LocalReduceMotion
import kotlinx.coroutines.delay

/*
 * Motion toolkit.
 *
 * Performance rules followed everywhere in this package:
 *  - Animated values are read inside graphicsLayer {}, offset {} or draw lambdas, so a
 *    running animation only re-runs the layer/draw phase, never recomposition.
 *  - Looping effects are skipped when the system "Remove animations" setting is on.
 *  - Entrance animations play once per screen visit, never again while scrolling.
 */

/** Springy press feedback (scale down while pressed) + click, with a ripple. */
fun Modifier.bounceClick(
    enabled: Boolean = true,
    pressedScale: Float = 0.95f,
    role: Role = Role.Button,
    onClickLabel: String? = null,
    onClick: () -> Unit,
): Modifier = composed {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale = animateFloatAsState(
        targetValue = if (pressed && enabled) pressedScale else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMediumLow),
        label = "press"
    )
    this
        .graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
        }
        .clickable(
            interactionSource = interaction,
            indication = ripple(color = LocalGlass.current.textPrimary),
            enabled = enabled,
            role = role,
            onClickLabel = onClickLabel,
            onClick = onClick
        )
}

/**
 * True for the first ~1.4 s a screen is shown. Pass it to [staggerIn] so list items that are
 * composed later (scrolled into view) appear instantly instead of replaying the entrance.
 */
@Composable
fun rememberRevealWindow(): Boolean {
    var open by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(1400)
        open = false
    }
    return open
}

/** Fade + rise + de-blur-like scale entrance, delayed by [index] for a cascading reveal. */
fun Modifier.staggerIn(index: Int, play: Boolean = true): Modifier = composed {
    val reduce = LocalReduceMotion.current
    if (!play || reduce || index > 12) return@composed Modifier
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(40L + index * 55L)
        progress.animateTo(1f, tween(durationMillis = 560, easing = EaseOutCubic))
    }
    Modifier.graphicsLayer {
        val p = progress.value
        alpha = p
        translationY = (1f - p) * 26.dp.toPx()
        val s = 0.97f + 0.03f * p
        scaleX = s
        scaleY = s
    }
}

/** Money text that counts up/down to [amount]. Only this Text recomposes per frame. */
@Composable
fun AnimatedAmountText(
    amount: Double,
    format: (Double) -> String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    durationMillis: Int = 950,
) {
    val reduce = LocalReduceMotion.current
    val anim = remember { Animatable(if (reduce) amount.toFloat() else 0f) }
    LaunchedEffect(amount) {
        if (reduce) anim.snapTo(amount.toFloat())
        else anim.animateTo(amount.toFloat(), tween(durationMillis, easing = EaseOutQuart))
    }
    Text(
        text = format(anim.value.toDouble()),
        style = style,
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Clip,
        modifier = modifier
    )
}
