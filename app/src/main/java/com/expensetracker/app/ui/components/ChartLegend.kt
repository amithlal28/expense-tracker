package com.expensetracker.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.expensetracker.app.ui.dashboard.DashboardViewModel
import com.expensetracker.app.ui.theme.DarkBorder
import com.expensetracker.app.ui.theme.DarkSurfaceVariant
import com.expensetracker.app.ui.theme.TextPrimary
import com.expensetracker.app.ui.theme.TextSecondary
import androidx.compose.foundation.border

data class LegendItem(
    val label: String,
    val color: Color,
    val amount: Double,
    val percentage: Float
)

@Composable
fun ChartLegend(
    items: List<LegendItem>,
    modifier: Modifier = Modifier,
    isDarkTheme: Boolean = false
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        val rows = items.chunked(2)
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { item ->
                    LegendItemRow(
                        item = item,
                        modifier = Modifier.weight(1f),
                        isDarkTheme = isDarkTheme
                    )
                }
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun LegendItemRow(
    item: LegendItem,
    modifier: Modifier = Modifier,
    isDarkTheme: Boolean = false
) {
    val glassColor = if (isDarkTheme) DarkSurfaceVariant else Color.White.copy(alpha = 0.85f)
    val borderColor = if (isDarkTheme) DarkBorder else Color.Black.copy(alpha = 0.1f)
    val textColor1 = if (isDarkTheme) TextPrimary else MaterialTheme.colorScheme.onSurface
    val textColor2 = if (isDarkTheme) TextSecondary else MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = modifier
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(item.color)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.label,
                style = MaterialTheme.typography.labelMedium,
                color = textColor1,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = DashboardViewModel.formatAmountShort(item.amount),
                style = MaterialTheme.typography.labelSmall,
                color = textColor2,
                fontWeight = FontWeight.Normal
            )
        }
        // Percentage badge
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(item.color.copy(alpha = 0.12f))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                text = "${item.percentage.toInt()}%",
                style = MaterialTheme.typography.labelSmall,
                color = item.color,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp
            )
        }
    }
}
