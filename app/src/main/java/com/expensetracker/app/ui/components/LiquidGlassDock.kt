package com.expensetracker.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.expensetracker.app.ui.components.glass.GlowFab
import com.expensetracker.app.ui.components.glass.bounceClick
import com.expensetracker.app.ui.components.glass.glass
import com.expensetracker.app.ui.theme.AppType
import com.expensetracker.app.ui.theme.LocalGlass
import com.expensetracker.app.ui.theme.LocalReduceMotion

/**
 * Floating bottom bar (design "Primary actions"): a glass pill with "Search" (icon + label),
 * the central 52dp primary Add button and "Transactions" (icon + label). [searchActive]
 * highlights Search (primary container) while Home is in search mode.
 * Slides up once on first show (graphicsLayer only).
 */
@Composable
fun LiquidGlassDock(
    onSearchClick: () -> Unit,
    onAddClick: () -> Unit,
    onTransactionsClick: () -> Unit,
    modifier: Modifier = Modifier,
    searchActive: Boolean = false,
) {
    val g = LocalGlass.current
    val reduce = LocalReduceMotion.current
    val enter = remember { Animatable(if (reduce) 1f else 0f) }
    LaunchedEffect(Unit) {
        enter.animateTo(1f, tween(240, easing = FastOutSlowInEasing))
    }
    val shape = RoundedCornerShape(50)
    Row(
        modifier = modifier
            .padding(start = 20.dp, end = 20.dp, bottom = 16.dp)
            .widthIn(max = 350.dp)
            .fillMaxWidth()
            .graphicsLayer {
                val p = enter.value
                translationY = (1f - p) * 48.dp.toPx()
                alpha = p
            }
            .glass(g, shape, elevated = true)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        DockButton(Icons.Rounded.Search, "Search", "Search expenses", searchActive, onSearchClick)
        GlowFab(icon = Icons.Rounded.Add, contentDescription = "Add expense", onClick = onAddClick, size = 52.dp)
        DockButton(Icons.AutoMirrored.Rounded.ReceiptLong, "Transactions", "All transactions", false, onTransactionsClick)
    }
}

@Composable
private fun DockButton(icon: ImageVector, label: String, description: String, active: Boolean, onClick: () -> Unit) {
    val g = LocalGlass.current
    val shape = RoundedCornerShape(50)
    val bg by animateColorAsState(if (active) g.primaryContainer else Color.Transparent, tween(120), label = "dockBg")
    val fg by animateColorAsState(if (active) g.textPrimary else g.textSecondary, tween(120), label = "dockFg")
    Row(
        modifier = Modifier
            .height(48.dp)
            .clip(shape)
            .background(bg)
            .bounceClick(pressedScale = 0.94f, onClickLabel = description, onClick = onClick)
            .semantics { selected = active }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(22.dp))
        Text(label, color = fg, style = AppType.labelLg, maxLines = 1)
    }
}
