package com.expensetracker.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.expensetracker.app.data.model.Expense
import com.expensetracker.app.data.model.ExpenseCategory
import com.expensetracker.app.ui.dashboard.DashboardViewModel
import com.expensetracker.app.ui.theme.AccentError
import com.expensetracker.app.ui.theme.AccentPrimary
import com.expensetracker.app.ui.theme.DarkSurfaceVariant
import com.expensetracker.app.ui.theme.TextPrimary
import com.expensetracker.app.ui.theme.TextSecondary
import androidx.compose.foundation.border
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.hazeChild
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
fun ExpenseCard(
    expense: Expense,
    index: Int,
    categories: List<ExpenseCategory>,
    onDelete: (String) -> Unit,
    onEdit: (Expense) -> Unit,
    modifier: Modifier = Modifier,
    isDarkTheme: Boolean = false,
    currencySymbol: String = "₹",
    hazeState: HazeState? = null
) {
    val category = categories.find { it.id == expense.categoryId } ?: ExpenseCategory(displayName = "Unknown")
    val categoryColor = remember(category.colorHex) {
        try {
            Color(android.graphics.Color.parseColor(category.colorHex))
        } catch (e: Exception) {
            AccentPrimary
        }
    }

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onDelete(expense.id)
            } else if (value == SwipeToDismissBoxValue.StartToEnd) {
                onEdit(expense)
            }
            false // Always return false to snap back. If confirmed, the item is removed from the list so the card goes away anyway.
        }
    )

    val glassColor = if (isDarkTheme) Color.White.copy(alpha = 0.03f) else Color.White.copy(alpha = 0.7f)
    val borderColor = if (isDarkTheme) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.05f)
    val textColor1 = if (isDarkTheme) TextPrimary else MaterialTheme.colorScheme.onSurface
    val textColor2 = if (isDarkTheme) TextSecondary else MaterialTheme.colorScheme.onSurfaceVariant

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            val color = when (dismissState.targetValue) {
                SwipeToDismissBoxValue.EndToStart -> AccentError.copy(alpha = 0.9f)
                SwipeToDismissBoxValue.StartToEnd -> AccentPrimary.copy(alpha = 0.9f)
                else -> Color.Transparent
            }
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .clip(CircleShape)
                    .background(color)
                    .padding(horizontal = 20.dp),
            ) {
                if (dismissState.targetValue == SwipeToDismissBoxValue.StartToEnd) {
                    Text(
                        text = "Edit",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.align(Alignment.CenterStart)
                    )
                } else if (dismissState.targetValue == SwipeToDismissBoxValue.EndToStart) {
                    Text(
                        text = "Delete",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.align(Alignment.CenterEnd)
                    )
                }
            }
        },
        enableDismissFromStartToEnd = true,
        modifier = modifier
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 2.dp,
                    shape = CircleShape,
                    ambientColor = categoryColor.copy(alpha = 0.08f),
                    spotColor = categoryColor.copy(alpha = 0.08f)
                )
                .border(
                    width = 1.dp,
                    brush = Brush.horizontalGradient(
                        0.0f to categoryColor,
                        0.15f to borderColor,
                        1.0f to borderColor
                    ),
                    shape = CircleShape
                ),
            shape = CircleShape,
            colors = CardDefaults.cardColors(
                containerColor = glassColor
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(76.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(modifier = Modifier.width(16.dp))

                // Emoji icon
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(categoryColor.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = category.emoji,
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                // Name, category, comment
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = expense.expenseName,
                        style = MaterialTheme.typography.titleSmall,
                        color = textColor1,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(categoryColor)
                        )
                        Text(
                            text = category.displayName,
                            style = MaterialTheme.typography.labelSmall,
                            color = textColor2,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "·",
                            style = MaterialTheme.typography.labelSmall,
                            color = textColor2
                        )
                        Text(
                            text = DashboardViewModel.formatDate(expense.date),
                            style = MaterialTheme.typography.labelSmall,
                            color = textColor2
                        )
                    }
                    if (expense.comment.isNotBlank()) {
                        Text(
                            text = expense.comment,
                            style = MaterialTheme.typography.bodySmall,
                            color = textColor2.copy(alpha = 0.7f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Amount
                Text(
                    text = DashboardViewModel.formatAmount(expense.amount, currencySymbol),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = textColor1,
                    modifier = Modifier.padding(end = 16.dp)
                )
            }
        }
    }
}
