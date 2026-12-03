package com.expensetracker.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.expensetracker.app.ui.components.glass.CategoryBadge
import com.expensetracker.app.ui.components.glass.GlassDims
import com.expensetracker.app.ui.components.glass.bounceClick
import com.expensetracker.app.ui.theme.AppType
import com.expensetracker.app.ui.theme.LocalGlass
import com.expensetracker.app.ui.theme.LocalReduceMotion
import kotlinx.coroutines.delay

data class LegendItem(
    val label: String,
    val emoji: String,
    val color: Color,
    val amountText: String,
    val percentage: Float,
    /** Bar fill (0..1): the category's share of the total. */
    val fraction: Float,
)

/**
 * Category breakdown under (or beside) the donut (design): recessed rows with a 36dp category
 * tile, name, share %, amount and a thin category-coloured bar. Rows are tappable and mirror the
 * donut's focused slice (selected row = primary container).
 */
@Composable
fun ChartLegend(
    items: List<LegendItem>,
    selectedIndex: Int?,
    onSelect: (Int?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEachIndexed { index, item ->
            LegendRow(
                item = item,
                index = index,
                selected = selectedIndex == index,
                onClick = { onSelect(if (selectedIndex == index) null else index) }
            )
        }
    }
}

@Composable
private fun LegendRow(
    item: LegendItem,
    index: Int,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val g = LocalGlass.current
    val reduce = LocalReduceMotion.current
    val shape = RoundedCornerShape(GlassDims.RowRadius)
    val bg by animateColorAsState(if (selected) g.primaryContainer else g.softFill, tween(120), label = "legendBg")
    val pct = when {
        item.percentage > 0f && item.percentage < 1f -> "<1%"
        else -> "${item.percentage.toInt()}%"
    }
    // Bar fills in once (draw phase only).
    val fill = remember { Animatable(if (reduce) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (!reduce) {
            delay(200L + index * 60L)
            fill.animateTo(1f, tween(900, easing = EaseOutCubic))
        }
    }
    val track = g.track
    val target = item.fraction.coerceIn(0f, 1f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(shape)
            .background(bg)
            .border(1.dp, g.softBorder, shape)
            .bounceClick(pressedScale = 0.98f, role = Role.Button, onClickLabel = "Inspect ${item.label}", onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CategoryBadge(emoji = item.emoji, color = item.color, size = 36.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    item.label,
                    color = g.textPrimary,
                    style = AppType.labelMd,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(pct, color = g.textSecondary, style = AppType.caption, maxLines = 1)
                Text(item.amountText, color = g.textPrimary, style = AppType.labelMd, maxLines = 1)
            }
            val light = lerp(item.color, Color.White, 0.4f)
            Spacer(
                Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .drawWithCache {
                        val radius = CornerRadius(size.height / 2f)
                        val brush = Brush.horizontalGradient(listOf(item.color, light), 0f, size.width)
                        onDrawBehind {
                            drawRoundRect(track, cornerRadius = radius)
                            val w = size.width * target * fill.value
                            if (w > 0.5f) {
                                drawRoundRect(brush, size = Size(w.coerceAtLeast(size.height), size.height), cornerRadius = radius)
                            }
                        }
                    }
            )
        }
    }
}
