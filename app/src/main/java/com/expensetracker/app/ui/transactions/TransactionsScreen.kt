package com.expensetracker.app.ui.transactions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.ui.draw.blur


import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.expensetracker.app.data.model.Expense
import com.expensetracker.app.ui.components.ExpenseCard
import com.expensetracker.app.ui.dashboard.AddExpenseSheet
import com.expensetracker.app.ui.dashboard.DashboardViewModel
import com.expensetracker.app.ui.dashboard.MonthPickerDialog
import com.expensetracker.app.ui.components.FilterChipRow
import com.expensetracker.app.data.repository.ExpenseFilter
import com.expensetracker.app.ui.theme.GradientStart
import com.expensetracker.app.ui.theme.GradientEnd
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(
    onNavigateBack: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var expenseToDelete by remember { mutableStateOf<String?>(null) }
    var showAddSheet by remember { mutableStateOf(false) }
    var showMonthPicker by remember { mutableStateOf(false) }
    var showDateRangePicker by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    

    val isDark = uiState.themePreference == com.expensetracker.app.data.repository.ThemePreference.DARK ||
        (uiState.themePreference == com.expensetracker.app.data.repository.ThemePreference.SYSTEM && androidx.compose.foundation.isSystemInDarkTheme())

    val showOverlay = expenseToDelete != null || showAddSheet || showMonthPicker || showDateRangePicker

    Scaffold(
        modifier = Modifier,
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Transactions", 
                        fontWeight = FontWeight.Bold
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { padding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            val expenses = uiState.expenses

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                // Filters
                FilterChipRow(
                    selectedFilter = uiState.selectedFilter,
                    customStartDate = uiState.customStartDate,
                    customEndDate = uiState.customEndDate,
                    selectedCategoryFilters = uiState.selectedCategoryFilters,
                    categories = uiState.categories,
                    onFilterSelected = { filter ->
                        if (filter == ExpenseFilter.SELECT_MONTH) {
                            showMonthPicker = true
                        } else if (filter == ExpenseFilter.CUSTOM_PERIOD) {
                            showDateRangePicker = true
                        } else {
                            viewModel.loadFilteredExpenses(filter)
                        }
                    },
                    onCategorySelected = { viewModel.filterByCategory(it) },
                    showCategories = false,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                if (expenses.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("📋", style = MaterialTheme.typography.displayMedium)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                "No transactions found.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                } else {
                    // Group expenses by date
                    val groupedExpenses = remember(expenses) {
                        groupExpensesByDate(expenses)
                    }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            ,
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        // Summary Bar
                        item {
                            TransactionsSummaryBar(
                                count = expenses.size,
                                total = expenses.sumOf { it.amount },
                                filter = uiState.selectedFilter,
                                currencySymbol = uiState.currencySymbol
                            )
                        }

                        groupedExpenses.forEach { (dateLabel, dayExpenses) ->
                        // Date section header
                        item(key = "header_$dateLabel") {
                            Text(
                                text = dateLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.5.sp,
                                modifier = Modifier.padding(start = 20.dp, top = 16.dp, bottom = 6.dp)
                            )
                        }

                        itemsIndexed(
                            items = dayExpenses,
                            key = { _, expense -> "trans_${expense.id}" }
                        ) { index, expense ->
                            ExpenseCard(
                                expense = expense,
                                index = index,
                                categories = uiState.categories,
                                onDelete = { expenseToDelete = it },
                                onEdit = {
                                    viewModel.updateDraftExpense(
                                        name = it.expenseName,
                                        amount = it.amount.toString(),
                                        categoryId = it.categoryId,
                                        date = it.date.toDate().time,
                                        comment = it.comment,
                                        expenseId = it.id
                                    )
                                    showAddSheet = true
                                },
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                                isDarkTheme = isDark,
                                currencySymbol = uiState.currencySymbol
                            )
                        }
                    }
                }
            }
        }
    }
}

    if (expenseToDelete != null) {
        AlertDialog(
            containerColor = if (isDark) Color(0xFF1E293B) else Color.White,
            onDismissRequest = { expenseToDelete = null },
            title = { Text("Delete Expense") },
            text = { Text("Are you sure you want to delete this expense? This action cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        expenseToDelete?.let { viewModel.deleteExpense(it) }
                        expenseToDelete = null
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { expenseToDelete = null }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }

    if (showAddSheet) {
        AddExpenseSheet(
            sheetState = sheetState,
            isSaving = uiState.isSaving,
            categories = uiState.categories,
            draftName = uiState.draftName,
            draftAmount = uiState.draftAmount,
            draftCategoryId = uiState.draftCategoryId,
            draftDateMillis = uiState.draftDate,
            draftComment = uiState.draftComment,
            currencySymbol = uiState.currencySymbol,
            onDismiss = {
                scope.launch { sheetState.hide() }
                showAddSheet = false
            },
            onSave = { name, amount, category, date, comment ->
                if (uiState.draftExpenseId != null) {
                    viewModel.updateExpense(uiState.draftExpenseId!!, name, amount, category, date, comment)
                } else {
                    viewModel.addExpense(name, amount, category, date, comment)
                }
                showAddSheet = false
            },
            onCreateCategory = { name, amount, category, date, comment ->
            },
            onDraftChange = { name, amount, categoryId, dateMillis, comment ->
                viewModel.updateDraftExpense(name, amount, categoryId, dateMillis, comment, uiState.draftExpenseId)
            }
        )
    }
    if (showMonthPicker) {
        MonthPickerDialog(
            onDismiss = { showMonthPicker = false },
            onMonthSelected = { start, end ->
                viewModel.setCustomDateRange(start, end, isMonthSelection = true)
                showMonthPicker = false
            }
        )
    }

    val dateRangePickerState = rememberDateRangePickerState()
    if (showDateRangePicker) {
        DatePickerDialog(
            onDismissRequest = { showDateRangePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val start = dateRangePickerState.selectedStartDateMillis
                        val end = dateRangePickerState.selectedEndDateMillis
                        if (start != null && end != null) {
                            viewModel.setCustomDateRange(start, end, isMonthSelection = false)
                            showDateRangePicker = false
                        }
                    },
                    enabled = dateRangePickerState.selectedStartDateMillis != null && dateRangePickerState.selectedEndDateMillis != null
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDateRangePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DateRangePicker(
                state = dateRangePickerState,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun TransactionsSummaryBar(count: Int, total: Double, filter: ExpenseFilter, currencySymbol: String = "₹") {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        GradientStart.copy(alpha = 0.1f),
                        GradientEnd.copy(alpha = 0.05f)
                    )
                )
            )
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            val filterText = when(filter) {
                ExpenseFilter.TODAY -> "Today"
                ExpenseFilter.THIS_WEEK -> "This Week"
                ExpenseFilter.THIS_MONTH -> "This Month"
                ExpenseFilter.THIS_YEAR -> "This Year"
                ExpenseFilter.ALL_TIME -> "All Time"
                ExpenseFilter.SELECT_MONTH -> "Selected Month"
                ExpenseFilter.CUSTOM_PERIOD -> "Custom Period"
            }
            Text(
                text = "$filterText ($count transactions)",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )
        }
        Text(
            text = DashboardViewModel.formatAmount(total, currencySymbol),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium
        )
    }
}

private fun groupExpensesByDate(expenses: List<Expense>): List<Pair<String, List<Expense>>> {
    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    
    val cal = Calendar.getInstance()
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    val todayStart = cal.timeInMillis
    val yesterdayStart = todayStart - 86400000L // 24 hours in millis

    val grouped = expenses.groupBy { expense ->
        val time = expense.date.toDate().time
        when {
            time >= todayStart -> "Today"
            time >= yesterdayStart && time < todayStart -> "Yesterday"
            else -> dateFormat.format(expense.date.toDate())
        }
    }

    // Preserve insertion order: Today first, then Yesterday, then by date descending
    val order = listOf("Today", "Yesterday")
    val sortedKeys = grouped.keys.sortedWith(Comparator { a, b ->
        val aIndex = order.indexOf(a)
        val bIndex = order.indexOf(b)
        when {
            aIndex >= 0 && bIndex >= 0 -> aIndex - bIndex
            aIndex >= 0 -> -1
            bIndex >= 0 -> 1
            else -> {
                // Both are date strings, sort descending
                try {
                    val dateA = dateFormat.parse(a)
                    val dateB = dateFormat.parse(b)
                    (dateB?.time ?: 0).compareTo(dateA?.time ?: 0)
                } catch (e: Exception) {
                    a.compareTo(b)
                }
            }
        }
    })

    return sortedKeys.map { key -> key to (grouped[key] ?: emptyList()) }
}
