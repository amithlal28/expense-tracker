package com.expensetracker.app.ui.components.glass

import android.graphics.BitmapFactory
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import com.expensetracker.app.R
import com.expensetracker.app.ui.theme.AppBackground
import com.expensetracker.app.ui.theme.BackgroundStore
import com.expensetracker.app.ui.theme.GlassColors
import com.expensetracker.app.ui.theme.LocalGlass
import com.expensetracker.app.ui.theme.LocalReduceMotion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * The backdrop behind every screen: the background the user picked in Settings (a photo with a
 * readability veil, an animated aurora, a gradient or plain). Switching cross-fades.
 *
 * Cheap to draw: photos are pre-softened bitmaps, gradients are cached shaders, and the aurora's
 * drift is read only in the draw phase (no recomposition per frame).
 */
@Composable
fun GlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val selected = BackgroundStore.selected
    Box(modifier = modifier.fillMaxSize()) {
        Crossfade(targetState = selected, animationSpec = tween(450), label = "backdrop") { bg ->
            BackdropLayer(bg, Modifier.fillMaxSize(), animate = true)
        }
        content()
    }
}

/** Draws one backdrop. Also used, non-animated, for the picker's preview tiles. */
@Composable
fun BackdropLayer(background: AppBackground, modifier: Modifier = Modifier, animate: Boolean = false) {
    val g = LocalGlass.current
    when (background) {
        AppBackground.LivingRoom -> PhotoBackdrop(modifier) {
            Image(
                painter = painterResource(R.drawable.bg_living_room),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        AppBackground.Custom -> {
            val bitmap = rememberCustomBackdrop()
            if (bitmap == null) {
                BackdropLayer(AppBackground.LivingRoom, modifier, animate)
            } else {
                PhotoBackdrop(modifier) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
        AppBackground.Aurora -> AuroraBackdrop(modifier, animate && !LocalReduceMotion.current)
        AppBackground.Plain -> {
            val base by animateColorAsState(g.base, tween(500), label = "plainBase")
            Box(modifier.drawBehind { drawRect(base) })
        }
        else -> GradientBackdrop(gradientStops(background, g), modifier)
    }
}

@Composable
private fun PhotoBackdrop(modifier: Modifier, image: @Composable () -> Unit) {
    val g = LocalGlass.current
    val top by animateColorAsState(g.veilTop, tween(500), label = "veilTop")
    val bottom by animateColorAsState(g.veilBottom, tween(500), label = "veilBottom")
    Box(modifier.drawBehind { drawRect(g.base) }) {
        image()
        Box(
            Modifier
                .fillMaxSize()
                .drawBehind { drawRect(Brush.verticalGradient(listOf(top, bottom))) }
        )
    }
}

@Composable
private fun rememberCustomBackdrop(): ImageBitmap? {
    val context = LocalContext.current
    val blur = BackgroundStore.blurCustom
    val version = BackgroundStore.customVersion
    val state = produceState<ImageBitmap?>(initialValue = null, blur, version) {
        value = withContext(Dispatchers.IO) {
            val f = BackgroundStore.customFile(context, blur)
            if (f.exists()) BitmapFactory.decodeFile(f.absolutePath)?.asImageBitmap() else null
        }
    }
    return state.value
}

/** Three-stop top-to-bottom gradients for the colour presets, per theme. */
private fun gradientStops(bg: AppBackground, g: GlassColors): List<Color> = if (g.isDark) {
    when (bg) {
        AppBackground.Dusk -> listOf(Color(0xFF3A2632), Color(0xFF231C1E), Color(0xFF3B2A20))
        AppBackground.Ocean -> listOf(Color(0xFF15313F), Color(0xFF141A1F), Color(0xFF1C2638))
        AppBackground.Forest -> listOf(Color(0xFF1E3127), Color(0xFF171B18), Color(0xFF2D2C1E))
        else -> listOf(g.base, g.base, g.base)
    }
} else {
    when (bg) {
        AppBackground.Dusk -> listOf(Color(0xFFF2E1DC), Color(0xFFF7F3F1), Color(0xFFEDE3F1))
        AppBackground.Ocean -> listOf(Color(0xFFD7E9F2), Color(0xFFF4F7F9), Color(0xFFDDE4F0))
        AppBackground.Forest -> listOf(Color(0xFFDDEBDF), Color(0xFFF5F6F2), Color(0xFFECE9D8))
        else -> listOf(g.base, g.base, g.base)
    }
}

@Composable
private fun GradientBackdrop(stops: List<Color>, modifier: Modifier) {
    val c0 by animateColorAsState(stops[0], tween(500), label = "g0")
    val c1 by animateColorAsState(stops[1], tween(500), label = "g1")
    val c2 by animateColorAsState(stops[2], tween(500), label = "g2")
    Box(
        modifier.drawWithCache {
            val brush = Brush.linearGradient(listOf(c0, c1, c2), start = Offset(0f, 0f), end = Offset(size.width * 0.6f, size.height))
            val glow = Brush.radialGradient(
                listOf(Color.White.copy(alpha = 0.06f), Color.Transparent),
                center = Offset(size.width * 0.2f, 0f),
                radius = size.width * 1.2f
            )
            onDrawBehind {
                drawRect(brush)
                drawRect(glow)
            }
        }
    )
}

/** Slowly drifting warm glows (the previous design's living background, recoloured). */
@Composable
private fun AuroraBackdrop(modifier: Modifier, animate: Boolean) {
    val g = LocalGlass.current
    val base by animateColorAsState(g.base, tween(500), label = "aBase")
    val c1 by animateColorAsState(g.blob1, tween(500), label = "a1")
    val c2 by animateColorAsState(g.blob2, tween(500), label = "a2")
    val c3 by animateColorAsState(g.blob3, tween(500), label = "a3")
    val d1 = drift(!animate, 14000)
    val d2 = drift(!animate, 18000)
    val d3 = drift(!animate, 16000)
    Box(
        modifier.drawWithCache {
            val w = size.width
            val h = size.height
            val unit = minOf(w, h * 0.6f)
            val r1 = unit * 0.95f
            val r2 = unit * 0.85f
            val r3 = unit * 1.0f
            fun glow(c: Color, r: Float) = Brush.radialGradient(
                0f to c,
                0.42f to c.copy(alpha = c.alpha * 0.62f),
                1f to Color.Transparent,
                center = Offset(r, r),
                radius = r
            )
            val b1 = glow(c1, r1)
            val b2 = glow(c2, r2)
            val b3 = glow(c3, r3)
            onDrawBehind {
                drawRect(base)
                val p1 = d1.value
                val p2 = d2.value
                val p3 = d3.value
                blob(b1, r1, -r1 * 0.75f + p1 * w * 0.24f, -r1 * 0.55f + p1 * h * 0.14f, 1f + 0.3f * p1)
                blob(b2, r2, w - r2 * 1.25f - p2 * w * 0.26f, h * 0.20f + p2 * h * 0.10f, 1.1f - 0.2f * p2)
                blob(b3, r3, -r3 * 0.35f + p3 * w * 0.18f, h - r3 * 1.45f - p3 * h * 0.14f, 0.9f + 0.3f * p3)
            }
        }
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.blob(
    brush: Brush,
    radius: Float,
    left: Float,
    top: Float,
    scaleBy: Float,
) {
    translate(left, top) {
        scale(scaleBy, pivot = Offset(radius, radius)) {
            drawCircle(brush = brush, radius = radius, center = Offset(radius, radius))
        }
    }
}

@Composable
private fun drift(still: Boolean, durationMillis: Int): State<Float> {
    if (still) return remember { mutableFloatStateOf(0.5f) }
    val t = rememberInfiniteTransition(label = "drift$durationMillis")
    return t.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis, easing = EaseInOutSine), RepeatMode.Reverse),
        label = "drift"
    )
}
