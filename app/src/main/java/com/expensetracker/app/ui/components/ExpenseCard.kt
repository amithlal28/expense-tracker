package com.expensetracker.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.expensetracker.app.data.model.Expense
import com.expensetracker.app.data.model.ExpenseCategory
import com.expensetracker.app.ui.components.glass.GlassDims
import com.expensetracker.app.ui.components.glass.glass
import com.expensetracker.app.ui.components.glass.softShadow
import com.expensetracker.app.ui.dashboard.DashboardViewModel
import com.expensetracker.app.ui.theme.AppType
import com.expensetracker.app.ui.theme.LocalGlass
import com.expensetracker.app.ui.theme.parseCategoryColor

/**
 * One expense as a glass pill row (design "Expense Rows List"): 40dp round category tile,
 * name, "Category · date", optional note, amount. Swipe right to edit (primary panel), swipe
 * left to delete (danger panel, asks to confirm). The panel fades in with the drag, read in
 * graphicsLayer (no recomposition).
 *
 * [highlightQuery]: when non-null the row uses the search-result style (radius-16 row, 12dp-
 * radius tile) and marks every occurrence of the query in the name and note.
 */
@Composable
fun ExpenseCard(
    expense: Expense,
    categories: List<ExpenseCategory>,
    onDelete: (String) -> Unit,
    onEdit: (Expense) -> Unit,
    modifier: Modifier = Modifier,
    currencySymbol: String = "₹",
    showDate: Boolean = true,
    highlightQuery: String? = null,
) {
    val g = LocalGlass.current
    val category = remember(expense.categoryId, categories) {
        categories.find { it.id == expense.categoryId } ?: ExpenseCategory(displayName = "Unknown", emoji = "💰")
    }
    val categoryColor = remember(category.colorHex) { parseCategoryColor(category.colorHex) }
    val searchStyle = highlightQuery != null

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.EndToStart -> onDelete(expense.id)
                SwipeToDismissBoxValue.StartToEnd -> onEdit(expense)
                else -> Unit
            }
            false // always snap back; a confirmed delete removes the row from the list
        }
    )
    val shape = if (searchStyle) RoundedCornerShape(GlassDims.RowRadius) else RoundedCornerShape(50)
    val tileShape = if (searchStyle) RoundedCornerShape(GlassDims.BadgeRadius) else CircleShape

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier.semantics {
            customActions = listOf(
                CustomAccessibilityAction("Edit") { onEdit(expense); true },
                CustomAccessibilityAction("Delete") { onDelete(expense.id); true },
            )
        },
        backgroundContent = {
            val direction = dismissState.dismissDirection
            val isDelete = direction == SwipeToDismissBoxValue.EndToStart
            val active = direction != SwipeToDismissBoxValue.Settled
            if (active) {
                val panel = if (isDelete) g.danger else g.primary
                val onPanel = if (isDelete) g.onDanger else g.onPrimary
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            alpha = (dismissState.progress.coerceIn(0f, 1f) * 4f).coerceAtMost(1f)
                        }
                        .clip(shape)
                        .background(panel)
                        .border(1.dp, g.softBorder, shape),
                    contentAlignment = if (isDelete) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Column(
                        modifier = Modifier
                            .width(84.dp)
                            .fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
                    ) {
                        Icon(
                            if (isDelete) Icons.Rounded.Delete else Icons.Rounded.Edit,
                            contentDescription = null,
                            tint = onPanel,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(if (isDelete) "Delete" else "Edit", color = onPanel, style = AppType.labelMd)
                    }
                }
            }
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .then(
                    if (searchStyle) Modifier
                    else Modifier.softShadow(shape, categoryColor, if (g.isDark) 0.22f else 0.14f, 16.dp)
                )
                .glass(g, shape)
                .padding(
                    start = 16.dp,
                    end = if (searchStyle) 16.dp else 20.dp,
                    top = 12.dp,
                    bottom = 12.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(tileShape)
                    .background(g.categoryTint(categoryColor))
                    .then(if (searchStyle) Modifier else Modifier.border(1.dp, categoryColor.copy(alpha = 0.45f), tileShape)),
                contentAlignment = Alignment.Center
            ) {
                Text(category.emoji, fontSize = 18.sp)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    highlighted(expense.expenseName, highlightQuery, g.primaryContainer),
                    color = g.textPrimary,
                    style = AppType.bodyStrong,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    if (showDate) "${category.displayName} · ${DashboardViewModel.formatDate(expense.date)}" else category.displayName,
                    color = g.textSecondary,
                    style = AppType.caption,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (expense.comment.isNotBlank()) {
                    Text(
                        highlighted(expense.comment, highlightQuery, g.primaryContainer),
                        color = g.textSecondary,
                        style = AppType.caption,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Text(
                DashboardViewModel.formatAmount(expense.amount, currencySymbol),
                color = g.textPrimary,
                style = AppType.bodyStrong,
                maxLines = 1
            )
        }
    }
}

/** Marks every case-insensitive occurrence of [query] in [text] (design: `<mark>` chip). */
private fun highlighted(text: String, query: String?, markColor: Color): AnnotatedString {
    val q = query?.trim().orEmpty()
    if (q.isEmpty()) return AnnotatedString(text)
    return buildAnnotatedString {
        var from = 0
        while (from <= text.length) {
            val hit = text.indexOf(q, from, ignoreCase = true)
            if (hit < 0) break
            append(text.substring(from, hit))
            withStyle(SpanStyle(background = markColor)) { append(text.substring(hit, hit + q.length)) }
            from = hit + q.length
        }
        if (from < text.length) append(text.substring(from))
    }
}
