package com.expensetracker.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.expensetracker.app.data.model.ExpenseCategory
import com.expensetracker.app.data.repository.ExpenseFilter
import com.expensetracker.app.ui.theme.AccentPrimary
import com.expensetracker.app.ui.theme.GradientStart

data class FilterOption(
    val label: String,
    val filter: ExpenseFilter? = null,
    val category: ExpenseCategory? = null
)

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
    val dateFormatter = remember { java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault()) }
    val monthFormatter = remember { java.text.SimpleDateFormat("MMM yyyy", java.util.Locale.getDefault()) }

    val monthLabel = if (selectedFilter == ExpenseFilter.SELECT_MONTH && customStartDate != null) {
        monthFormatter.format(java.util.Date(customStartDate))
    } else "Select Month"

    val customLabel = if (selectedFilter == ExpenseFilter.CUSTOM_PERIOD && customStartDate != null) {
        if (customEndDate != null) "${dateFormatter.format(java.util.Date(customStartDate))} - ${dateFormatter.format(java.util.Date(customEndDate))}"
        else "Since ${dateFormatter.format(java.util.Date(customStartDate))}"
    } else "Custom Period"

    val filters = listOf(
        FilterOption("Today", filter = ExpenseFilter.TODAY),
        FilterOption("This Week", filter = ExpenseFilter.THIS_WEEK),
        FilterOption("This Month", filter = ExpenseFilter.THIS_MONTH),
        FilterOption("This Year", filter = ExpenseFilter.THIS_YEAR),
        FilterOption("All Time", filter = ExpenseFilter.ALL_TIME),
        FilterOption(monthLabel, filter = ExpenseFilter.SELECT_MONTH),
        FilterOption(customLabel, filter = ExpenseFilter.CUSTOM_PERIOD)
    )

    Column(modifier = modifier.fillMaxWidth()) {
        // Time Filters Row
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filters.forEach { option ->
                val isSelected = option.filter == selectedFilter
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        option.filter?.let {
                            onFilterSelected(it)
                        }
                    },
                    label = {
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = Color.Transparent,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        selectedContainerColor = GradientStart.copy(alpha = 0.1f),
                        selectedLabelColor = GradientStart
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                        selectedBorderColor = GradientStart.copy(alpha = 0.5f),
                        enabled = true,
                        selected = isSelected
                    ),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(100)
                )
            }
        }

        if (showCategories) {
            Spacer(modifier = Modifier.height(2.dp))

            // Category Filters Row
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // "All" Category Option
                val isAllSelected = selectedCategoryFilters.isEmpty()
                FilterChip(
                    selected = isAllSelected,
                    onClick = { onCategorySelected(null) },
                    label = {
                        Text(
                            text = "All Categories",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isAllSelected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = Color.Transparent,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        selectedContainerColor = GradientStart.copy(alpha = 0.1f),
                        selectedLabelColor = GradientStart
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                        selectedBorderColor = GradientStart.copy(alpha = 0.5f),
                        enabled = true,
                        selected = isAllSelected
                    ),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(100)
                )

                categories.forEach { cat ->
                    val isSelected = selectedCategoryFilters.any { it.id == cat.id }
                    val color = try {
                        Color(android.graphics.Color.parseColor(cat.colorHex))
                    } catch (e: Exception) {
                        AccentPrimary
                    }

                    FilterChip(
                        selected = isSelected,
                        onClick = { onCategorySelected(cat) },
                        label = {
                            Text(
                                text = "${cat.emoji} ${cat.displayName}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color.Transparent,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                            selectedContainerColor = color.copy(alpha = 0.1f),
                            selectedLabelColor = color
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                            selectedBorderColor = color.copy(alpha = 0.5f),
                            enabled = true,
                            selected = isSelected
                        ),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(100)
                    )
                }
            }
        }
    }
}
