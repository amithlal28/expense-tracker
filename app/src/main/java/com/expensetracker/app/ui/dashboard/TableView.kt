package com.expensetracker.app.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.expensetracker.app.data.model.Expense
import com.expensetracker.app.data.model.ExpenseCategory
import com.expensetracker.app.ui.components.glass.GlassDims
import com.expensetracker.app.ui.theme.AppType
import com.expensetracker.app.ui.theme.GlassColors
import com.expensetracker.app.ui.theme.LocalGlass

/*
 * Compact data table (design "Compact Data Table Card"): one glass card made of lazy rows. The
 * header closes the top corners (its border's bottom edge is the header rule), body rows carry
 * the card's side edges and a hairline divider, and the last row closes the bottom corners.
 * A flat fill (mid-point of the glass gradient) keeps the segments seamless.
 */

private val TableTop = RoundedCornerShape(topStart = GlassDims.CardRadius, topEnd = GlassDims.CardRadius)
private val TableBottom = RoundedCornerShape(bottomStart = GlassDims.CardRadius, bottomEnd = GlassDims.CardRadius)

private const val W_DATE = 0.20f
private const val W_ITEM = 0.42f
private const val W_CAT = 0.16f
private const val W_AMOUNT = 0.22f

private fun GlassColors.tableFill() = lerp(glassTop, glassBottom, 0.5f)

@Composable
fun TableViewHeader(modifier: Modifier = Modifier) {
    val g = LocalGlass.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(TableTop)
            .background(g.tableFill())
            .border(1.dp, g.borderBrush, TableTop)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HeaderCell("Date", Modifier.weight(W_DATE).padding(start = 16.dp, end = 8.dp))
        HeaderCell("Item", Modifier.weight(W_ITEM).padding(horizontal = 8.dp))
        HeaderCell("Category", Modifier.weight(W_CAT).padding(horizontal = 4.dp), TextAlign.Center)
        HeaderCell("Amount", Modifier.weight(W_AMOUNT).padding(start = 8.dp, end = 16.dp), TextAlign.End)
    }
}

@Composable
private fun HeaderCell(text: String, modifier: Modifier, align: TextAlign = TextAlign.Start) {
    Text(
        text,
        color = LocalGlass.current.textSecondary,
        style = AppType.sectionLabel,
        textAlign = align,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Visible,
        modifier = modifier
    )
}

@Composable
fun TableViewRow(
    expense: Expense,
    categories: List<ExpenseCategory>,
    isLast: Boolean,
    modifier: Modifier = Modifier,
    currencySymbol: String = "₹",
) {
    val g = LocalGlass.current
    val category = remember(expense.categoryId, categories) {
        categories.find { it.id == expense.categoryId } ?: ExpenseCategory(displayName = "Unknown", emoji = "💰")
    }
    val date = remember(expense.date) {
        java.text.SimpleDateFormat("dd MMM", java.util.Locale.getDefault()).format(expense.date.toDate())
    }
    val edge = g.borderBottom
    val divider = g.divider
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isLast) Modifier
                    .clip(TableBottom)
                    .background(g.tableFill())
                    .drawBehind {
                        // Rounded outline without its top edge (the row above draws the divider).
                        val w = 1.dp.toPx()
                        clipRect(top = w) {
                            drawOutline(TableBottom.createOutline(size, layoutDirection, this), edge, style = Stroke(w * 2))
                        }
                    }
                else Modifier
                    .background(g.tableFill())
                    .drawBehind {
                        val w = 1.dp.toPx()
                        // Card side edges + the row divider.
                        drawRect(edge, topLeft = Offset.Zero, size = androidx.compose.ui.geometry.Size(w, size.height))
                        drawRect(edge, topLeft = Offset(size.width - w, 0f), size = androidx.compose.ui.geometry.Size(w, size.height))
                        drawRect(divider, topLeft = Offset(w, size.height - w), size = androidx.compose.ui.geometry.Size(size.width - 2 * w, w))
                    }
            )
            .semantics(mergeDescendants = true) {}
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            date,
            color = g.textSecondary,
            style = AppType.caption,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.weight(W_DATE).padding(start = 16.dp, end = 8.dp)
        )
        Text(
            expense.expenseName,
            color = g.textPrimary,
            style = AppType.labelMd,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(W_ITEM).padding(horizontal = 8.dp)
        )
        Text(
            category.emoji,
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .weight(W_CAT)
                .padding(horizontal = 4.dp)
                .semantics { contentDescription = category.displayName }
        )
        Text(
            DashboardViewModel.formatAmount(expense.amount, currencySymbol),
            color = g.textPrimary,
            style = AppType.labelMd,
            textAlign = TextAlign.End,
            maxLines = 1,
            modifier = Modifier.weight(W_AMOUNT).padding(start = 8.dp, end = 16.dp)
        )
    }
}
