package com.expensetracker.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.expensetracker.app.data.model.ExpenseCategory
import com.expensetracker.app.data.repository.ExpenseFilter
import com.expensetracker.app.ui.components.glass.GlassDims
import com.expensetracker.app.ui.components.glass.bounceClick
import com.expensetracker.app.ui.components.glass.glass
import com.expensetracker.app.ui.theme.AppType
import com.expensetracker.app.ui.theme.LocalGlass
import com.expensetracker.app.ui.theme.LocalReduceMotion

data class FilterOption(
    val label: String,
    val filter: ExpenseFilter? = null,
    val category: ExpenseCategory? = null
)

/**
 * Filter row (design): two pill chips — period ("This week ▾") and categories ("All
 * categories ▾") — each opening a glass menu:
 *  - Period (radio): Today / This week / This month / This year / All time, then
 *    "Select month…" and "Custom period…" (handled by the caller through [onFilterSelected]).
 *  - Categories (multi-select, stays open while you pick): All categories + every category.
 * Callbacks are unchanged, so the ViewModel logic is untouched.
 */
@Composable
fun FilterChipRow(
    selectedFilter: ExpenseFilter,
    customStartDate: Long?,
    customEndDate: Long?,
    selectedCategoryFilters: Set<ExpenseCategory>,
    categories: List<ExpenseCategory>,
    onFilterSelected: (ExpenseFilter) -> Unit,
    onCategorySelected: (ExpenseCategory?) -> Unit,
    showCategories: Boolean = true,
    modifier: Modifier = Modifier
) {
    val currentLabel = periodChipLabel(selectedFilter, customStartDate, customEndDate)
    val categoryLabel = when (selectedCategoryFilters.size) {
        0 -> "All categories"
        1 -> selectedCategoryFilters.first().let { "${it.emoji} ${it.displayName}" }
        else -> "${selectedCategoryFilters.size} categories"
    }

    var periodOpen by remember { mutableStateOf(false) }
    var categoryOpen by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = GlassDims.Gutter),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // ── Period ──
        Box {
            DropdownChip(
                text = currentLabel,
                active = periodOpen,
                open = periodOpen,
                onClick = { periodOpen = true },
                description = "Period: $currentLabel"
            )
            PeriodMenu(
                expanded = periodOpen,
                onDismiss = { periodOpen = false },
                selectedFilter = selectedFilter,
                customStartDate = customStartDate,
                customEndDate = customEndDate,
                onFilterSelected = onFilterSelected
            )
        }

        // ── Categories ──
        if (showCategories) {
            Box {
                DropdownChip(
                    text = categoryLabel,
                    active = categoryOpen || selectedCategoryFilters.isNotEmpty(),
                    open = categoryOpen,
                    onClick = { categoryOpen = true },
                    description = "Categories: $categoryLabel"
                )
                if (categoryOpen) {
                    GlassMenuPopup(onDismiss = { categoryOpen = false }, width = 264.dp, alignEnd = true) {
                        val allSelected = selectedCategoryFilters.isEmpty()
                        MenuRow(
                            text = "All categories",
                            selected = allSelected,
                            strong = true,
                            trailing = if (allSelected) Icons.Rounded.Check else null,
                            onClick = {
                                onCategorySelected(null)
                                categoryOpen = false
                            }
                        )
                        MenuSeparator()
                        categories.forEach { cat ->
                            val isSelected = selectedCategoryFilters.any { it.id == cat.id }
                            MenuRow(
                                text = "${cat.emoji} ${cat.displayName}",
                                selected = isSelected,
                                trailing = if (isSelected) Icons.Rounded.Check else null,
                                onClick = { onCategorySelected(cat) } // multi-select: menu stays open
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Label of the period chip ("This week", "Dec 2026", "01 Dec 26 – 07 Dec 26"…). */
fun periodChipLabel(selectedFilter: ExpenseFilter, customStartDate: Long?, customEndDate: Long?): String {
    val dateFormatter = java.text.SimpleDateFormat("dd MMM yy", java.util.Locale.getDefault())
    val monthFormatter = java.text.SimpleDateFormat("MMM yyyy", java.util.Locale.getDefault())
    return when (selectedFilter) {
        ExpenseFilter.TODAY -> "Today"
        ExpenseFilter.THIS_WEEK -> "This week"
        ExpenseFilter.THIS_MONTH -> "This month"
        ExpenseFilter.THIS_YEAR -> "This year"
        ExpenseFilter.ALL_TIME -> "All time"
        ExpenseFilter.SELECT_MONTH ->
            customStartDate?.let { monthFormatter.format(java.util.Date(it)) } ?: "Select month"
        ExpenseFilter.CUSTOM_PERIOD -> when {
            customStartDate != null && customEndDate != null ->
                "${dateFormatter.format(java.util.Date(customStartDate))} – ${dateFormatter.format(java.util.Date(customEndDate))}"
            customStartDate != null -> "Since ${dateFormatter.format(java.util.Date(customStartDate))}"
            else -> "Custom period"
        }
    }
}

/**
 * The period menu (design "Select period"), anchored to its parent Box. Also used on its own,
 * e.g. by the Home "Change period filter" action.
 */
@Composable
fun PeriodMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    selectedFilter: ExpenseFilter,
    customStartDate: Long?,
    customEndDate: Long?,
    onFilterSelected: (ExpenseFilter) -> Unit,
    alignEnd: Boolean = false,
) {
    if (!expanded) return
    val monthFormatter = remember { java.text.SimpleDateFormat("MMM yyyy", java.util.Locale.getDefault()) }
    val presets = listOf(
        "Today" to ExpenseFilter.TODAY,
        "This week" to ExpenseFilter.THIS_WEEK,
        "This month" to ExpenseFilter.THIS_MONTH,
        "This year" to ExpenseFilter.THIS_YEAR,
        "All time" to ExpenseFilter.ALL_TIME,
    )
    val monthActive = selectedFilter == ExpenseFilter.SELECT_MONTH
    val customActive = selectedFilter == ExpenseFilter.CUSTOM_PERIOD
    GlassMenuPopup(onDismiss = onDismiss, width = 236.dp, alignEnd = alignEnd) {
        presets.forEach { (label, filter) ->
            val isSelected = filter == selectedFilter
            MenuRow(
                text = label,
                selected = isSelected,
                trailing = if (isSelected) Icons.Rounded.Check else null,
                onClick = {
                    onDismiss()
                    onFilterSelected(filter)
                }
            )
        }
        MenuSeparator()
        MenuRow(
            text = if (monthActive && customStartDate != null) monthFormatter.format(java.util.Date(customStartDate)) else "Select month…",
            selected = monthActive,
            trailing = Icons.Rounded.CalendarMonth,
            trailingMuted = true,
            onClick = {
                onDismiss()
                onFilterSelected(ExpenseFilter.SELECT_MONTH)
            }
        )
        MenuRow(
            text = if (customActive) periodChipLabel(selectedFilter, customStartDate, customEndDate) else "Custom period…",
            selected = customActive,
            trailing = Icons.Rounded.DateRange,
            trailingMuted = true,
            onClick = {
                onDismiss()
                onFilterSelected(ExpenseFilter.CUSTOM_PERIOD)
            }
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Pieces
// ─────────────────────────────────────────────────────────────────────────────

/** Pill filter chip (h36, px16): glass when idle; primary container + primary border when active. */
@Composable
private fun DropdownChip(
    text: String,
    active: Boolean,
    open: Boolean,
    onClick: () -> Unit,
    description: String,
) {
    val g = LocalGlass.current
    val shape = RoundedCornerShape(50)
    val rotation = animateFloatAsState(if (open) 180f else 0f, tween(120), label = "chev")
    Row(
        modifier = Modifier
            .height(GlassDims.ChipHeight)
            .then(
                if (active) Modifier
                    .clip(shape)
                    .background(g.primaryContainer)
                    .border(1.dp, g.primary, shape)
                else Modifier.glass(g, shape)
            )
            .bounceClick(pressedScale = 0.96f, onClickLabel = description, onClick = onClick)
            .padding(start = 16.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(text, color = g.textPrimary, style = AppType.labelLg, maxLines = 1)
        Icon(
            Icons.Rounded.ExpandMore,
            contentDescription = null,
            tint = if (active) g.textPrimary else g.textSecondary,
            modifier = Modifier
                .size(18.dp)
                .graphicsLayer { rotationZ = rotation.value }
        )
    }
}

/** Positions a menu under its anchor (or above it when there is no room), kept on screen. */
private class MenuPositionProvider(
    private val gapPx: Int,
    private val marginPx: Int,
    private val alignEnd: Boolean,
    /** Transparent margin around the card (room for its shadow), compensated here. */
    private val padPx: Int,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize
    ): IntOffset {
        val rawX = if (alignEnd) anchorBounds.right + padPx - popupContentSize.width else anchorBounds.left - padPx
        val minX = marginPx - padPx
        val maxX = (windowSize.width - popupContentSize.width - minX).coerceAtLeast(minX)
        val x = rawX.coerceIn(minX, maxX)
        val below = anchorBounds.bottom + gapPx - padPx
        val y = if (below + popupContentSize.height <= windowSize.height - minX) below
        else (anchorBounds.top - gapPx + padPx - popupContentSize.height).coerceAtLeast(minX)
        return IntOffset(x, y)
    }
}

/** Glass menu card (design: radius 20, py 8) in a focusable popup; fades/scales in over 120 ms. */
@Composable
private fun GlassMenuPopup(
    onDismiss: () -> Unit,
    width: Dp,
    alignEnd: Boolean,
    content: @Composable ColumnScope.() -> Unit,
) {
    val g = LocalGlass.current
    val reduce = LocalReduceMotion.current
    val density = LocalDensity.current
    val provider = remember(alignEnd, density) {
        with(density) { MenuPositionProvider(6.dp.roundToPx(), 12.dp.roundToPx(), alignEnd, 8.dp.roundToPx()) }
    }
    val enter = remember { Animatable(if (reduce) 1f else 0f) }
    LaunchedEffect(Unit) { enter.animateTo(1f, tween(120, easing = FastOutSlowInEasing)) }
    val shape = RoundedCornerShape(GlassDims.CardRadius)
    Popup(
        popupPositionProvider = provider,
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true)
    ) {
        Column(
            modifier = Modifier
                .graphicsLayer {
                    val p = enter.value
                    alpha = p
                    val s = 0.96f + 0.04f * p
                    scaleX = s
                    scaleY = s
                    transformOrigin = TransformOrigin(if (alignEnd) 1f else 0f, 0f)
                }
                .padding(8.dp) // room for the shadow
                .width(width)
                .heightIn(max = 420.dp)
                .shadow(12.dp, shape, ambientColor = g.shadow, spotColor = g.shadow)
                .clip(shape)
                .background(g.dialog)
                .border(1.dp, g.borderBrush, shape)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 8.dp),
            content = content
        )
    }
}

@Composable
private fun MenuRow(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    strong: Boolean = false,
    trailing: ImageVector? = null,
    trailingMuted: Boolean = false,
) {
    val g = LocalGlass.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .then(if (selected) Modifier.background(g.primaryContainer) else Modifier)
            .bounceClick(pressedScale = 1f, role = Role.Button, onClick = onClick)
            .semantics { this.selected = selected }
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text,
            color = g.textPrimary,
            style = if (selected || strong) AppType.bodyStrong else AppType.body,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            Icon(
                trailing,
                contentDescription = null,
                tint = if (trailingMuted && !selected) g.textSecondary else g.primary,
                modifier = Modifier.size(if (trailingMuted) 18.dp else 20.dp)
            )
        }
    }
}

@Composable
private fun MenuSeparator() {
    val g = LocalGlass.current
    Spacer(
        Modifier
            .padding(vertical = 4.dp)
            .fillMaxWidth()
            .height(1.dp)
            .background(g.divider)
    )
}
