package com.expensetracker.app.ui.transactions

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.expensetracker.app.data.model.Expense
import com.expensetracker.app.data.model.ExpenseCategory
import com.expensetracker.app.data.repository.ExpenseFilter
import com.expensetracker.app.ui.components.glass.AdaptiveContent
import com.expensetracker.app.ui.components.glass.AnimatedAmountText
import com.expensetracker.app.ui.components.glass.GlassAlertDialog
import com.expensetracker.app.ui.components.glass.GlassCard
import com.expensetracker.app.ui.components.glass.GlassChip
import com.expensetracker.app.ui.components.glass.GlassDims
import com.expensetracker.app.ui.components.glass.GlassEmptyState
import com.expensetracker.app.ui.components.glass.GlassSnackbarHost
import com.expensetracker.app.ui.components.glass.GlassTopBar
import com.expensetracker.app.ui.components.glass.bounceClick
import com.expensetracker.app.ui.components.glass.glass
import com.expensetracker.app.ui.components.glass.rememberRevealWindow
import com.expensetracker.app.ui.components.glass.staggerIn
import com.expensetracker.app.ui.dashboard.AddExpenseSheet
import com.expensetracker.app.ui.dashboard.DashboardViewModel
import com.expensetracker.app.ui.dashboard.MonthPickerDialog
import com.expensetracker.app.ui.theme.AppType
import com.expensetracker.app.ui.theme.LocalGlass
import com.expensetracker.app.ui.theme.parseCategoryColor
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(
    onNavigateBack: () -> Unit,
    onManageCategories: () -> Unit = {},
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val g = LocalGlass.current
    val uiState by viewModel.uiState.collectAsState()
    var expenseToDelete by rememberSaveable { mutableStateOf<String?>(null) }
    var showAddSheet by rememberSaveable { mutableStateOf(false) }
    var showMonthPicker by remember { mutableStateOf(false) }
    var showDateRangePicker by remember { mutableStateOf(false) }
    // Hoisted so the empty state's "Change period filter" can open the period menu.
    var periodMenuOpen by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearError()
        }
    }

    // Keep the sheet open while saving; close it only once the save actually succeeded.
    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            showAddSheet = false
            viewModel.clearSaveSuccess()
            snackbarHostState.showSnackbar("Expense saved")
        }
    }

    val onFilterSelected: (ExpenseFilter) -> Unit = { filter ->
        when (filter) {
            ExpenseFilter.SELECT_MONTH -> showMonthPicker = true
            ExpenseFilter.CUSTOM_PERIOD -> showDateRangePicker = true
            else -> viewModel.loadFilteredExpenses(filter)
        }
    }

    val startEdit: (Expense) -> Unit = {
        viewModel.updateDraftExpense(
            name = it.expenseName,
            amount = formatDraftAmount(it.amount),
            categoryId = it.categoryId,
            date = it.date.toDate().time,
            comment = it.comment,
            expenseId = it.id
        )
        showAddSheet = true
    }

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            GlassTopBar(title = "Transactions", onBack = onNavigateBack)
        },
        snackbarHost = { GlassSnackbarHost(snackbarHostState) }
    ) { padding ->
        AdaptiveContent(modifier = Modifier.padding(top = padding.calculateTopPadding())) {
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = g.primary, strokeWidth = 3.dp)
                }
            } else {
                val expenses = uiState.expenses
                val reveal = rememberRevealWindow()
                val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                val periodLabel = periodLabel(uiState.selectedFilter, uiState.customStartDate, uiState.customEndDate)

                Column(modifier = Modifier.fillMaxSize()) {
                    // ── Period filter chip ──
                    PeriodFilterChip(
                        label = periodLabel,
                        selectedFilter = uiState.selectedFilter,
                        customStartDate = uiState.customStartDate,
                        customEndDate = uiState.customEndDate,
                        open = periodMenuOpen,
                        onOpenChange = { periodMenuOpen = it },
                        onFilterSelected = onFilterSelected,
                        modifier = Modifier
                            .staggerIn(0, reveal)
                            .padding(start = GlassDims.Gutter, end = GlassDims.Gutter, top = 8.dp, bottom = 16.dp)
                    )

                    if (expenses.isEmpty()) {
                        // ── Empty state (centred in the remaining space) ──
                        BoxWithConstraints(modifier = Modifier.fillMaxWidth().weight(1f)) {
                            val available = maxHeight
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState())
                                    .heightIn(min = available)
                                    .padding(start = GlassDims.Gutter, end = GlassDims.Gutter, bottom = navBottom + 32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                GlassEmptyState(
                                    icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                                    title = "No transactions in this period",
                                    subtitle = "Try switching the period filter or log a new expense",
                                    actionText = "Change period filter",
                                    onAction = { periodMenuOpen = true },
                                    modifier = Modifier.staggerIn(1, reveal)
                                )
                            }
                        }
                    } else {
                        val groupedExpenses = remember(expenses) { groupExpensesByDay(expenses) }
                        val total = remember(expenses) { expenses.sumOf { it.amount } }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = GlassDims.Gutter,
                                end = GlassDims.Gutter,
                                bottom = navBottom + 32.dp
                            )
                        ) {
                            // ── Summary ──
                            item(key = "summary", contentType = "summary") {
                                TransactionsSummaryCard(
                                    title = periodLabel,
                                    count = expenses.size,
                                    total = total,
                                    currencySymbol = uiState.currencySymbol,
                                    modifier = Modifier
                                        .animateItem()
                                        .staggerIn(1, reveal)
                                )
                            }

                            // Running visual position (headers + rows) for the entrance cascade.
                            // staggerIn caps itself, so later rows simply appear.
                            var position = 2
                            groupedExpenses.forEachIndexed { groupIndex, group ->
                                val headerPos = position++
                                item(key = "header_${group.dayStart}", contentType = "header") {
                                    DayHeader(
                                        label = group.label,
                                        total = DashboardViewModel.formatAmount(group.total, uiState.currencySymbol),
                                        modifier = Modifier
                                            .animateItem()
                                            .staggerIn(headerPos, reveal)
                                            .padding(
                                                top = if (groupIndex == 0) 16.dp else GlassDims.SectionGap,
                                                bottom = 8.dp
                                            )
                                    )
                                }

                                val basePos = position
                                position += group.expenses.size
                                itemsIndexed(
                                    items = group.expenses,
                                    key = { _, expense -> "trans_${expense.id}" },
                                    contentType = { _, _ -> "expense" }
                                ) { index, expense ->
                                    TransactionRow(
                                        expense = expense,
                                        categories = uiState.categories,
                                        currencySymbol = uiState.currencySymbol,
                                        onDelete = { expenseToDelete = it },
                                        onEdit = startEdit,
                                        modifier = Modifier
                                            .animateItem()
                                            .staggerIn(basePos + index, reveal)
                                            .padding(top = if (index == 0) 0.dp else GlassDims.CardGap)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (expenseToDelete != null) {
        GlassAlertDialog(
            title = "Delete expense?",
            message = "This can't be undone.",
            confirmText = "Delete",
            onConfirm = {
                expenseToDelete?.let { viewModel.deleteExpense(it) }
                expenseToDelete = null
            },
            onDismiss = { expenseToDelete = null },
            destructive = true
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
                val id = uiState.draftExpenseId
                if (id != null) {
                    viewModel.updateExpense(id, name, amount, category, date, comment)
                } else {
                    viewModel.addExpense(name, amount, category, date, comment)
                }
            },
            onCreateCategory = { name, amount, category, date, comment ->
                viewModel.updateDraftExpense(name, amount, category?.id, date.time, comment, uiState.draftExpenseId)
                onManageCategories()
            },
            onDraftChange = { name, amount, categoryId, dateMillis, comment ->
                viewModel.updateDraftExpense(name, amount, categoryId, dateMillis, comment, uiState.draftExpenseId)
            },
            isEditing = uiState.draftExpenseId != null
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

    if (showDateRangePicker) {
        com.expensetracker.app.ui.dashboard.CustomPeriodDialog(
            onDismiss = { showDateRangePicker = false },
            onConfirm = { start, end ->
                viewModel.setCustomDateRange(start, end, isMonthSelection = false)
                showDateRangePicker = false
            }
        )
    }
}

/** "340" for whole amounts (instead of Double's "340.0"), otherwise the plain decimal. */
private fun formatDraftAmount(amount: Double): String =
    if (amount % 1.0 == 0.0) amount.toLong().toString() else amount.toString()

// ─────────────────────────────────────────────────────────────────────────────
// Period filter
// ─────────────────────────────────────────────────────────────────────────────

private val monthFormat get() = SimpleDateFormat("MMM yyyy", Locale.getDefault())
private val shortDateFormat get() = SimpleDateFormat("dd MMM yy", Locale.getDefault())

/** Human label of the active period (chip + summary card title). */
private fun periodLabel(filter: ExpenseFilter, start: Long?, end: Long?): String = when (filter) {
    ExpenseFilter.TODAY -> "Today"
    ExpenseFilter.THIS_WEEK -> "This week"
    ExpenseFilter.THIS_MONTH -> "This month"
    ExpenseFilter.THIS_YEAR -> "This year"
    ExpenseFilter.ALL_TIME -> "All time"
    ExpenseFilter.SELECT_MONTH -> start?.let { monthFormat.format(Date(it)) } ?: "Selected month"
    ExpenseFilter.CUSTOM_PERIOD -> when {
        start != null && end != null -> "${shortDateFormat.format(Date(start))} – ${shortDateFormat.format(Date(end))}"
        start != null -> "Since ${shortDateFormat.format(Date(start))}"
        else -> "Custom period"
    }
}

/**
 * The design's single period chip ("This week ▾") with the period menu: Today / This week /
 * This month / This year / All time / Select month… / Custom period….
 */
@Composable
private fun PeriodFilterChip(
    label: String,
    selectedFilter: ExpenseFilter,
    customStartDate: Long?,
    customEndDate: Long?,
    open: Boolean,
    onOpenChange: (Boolean) -> Unit,
    onFilterSelected: (ExpenseFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    val g = LocalGlass.current
    val options = listOf(
        "Today" to ExpenseFilter.TODAY,
        "This week" to ExpenseFilter.THIS_WEEK,
        "This month" to ExpenseFilter.THIS_MONTH,
        "This year" to ExpenseFilter.THIS_YEAR,
        "All time" to ExpenseFilter.ALL_TIME,
        (if (selectedFilter == ExpenseFilter.SELECT_MONTH && customStartDate != null)
            periodLabel(ExpenseFilter.SELECT_MONTH, customStartDate, null) else "Select month…") to ExpenseFilter.SELECT_MONTH,
        (if (selectedFilter == ExpenseFilter.CUSTOM_PERIOD && customStartDate != null)
            periodLabel(ExpenseFilter.CUSTOM_PERIOD, customStartDate, customEndDate) else "Custom period…") to ExpenseFilter.CUSTOM_PERIOD,
    )
    val rotation by animateFloatAsState(if (open) 180f else 0f, tween(120), label = "periodChevron")

    Box(modifier = modifier) {
        GlassChip(
            text = label,
            selected = open,
            onClick = { onOpenChange(true) },
            trailing = {
                Icon(
                    Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = g.textSecondary,
                    modifier = Modifier
                        .size(18.dp)
                        .graphicsLayer { rotationZ = rotation }
                )
            }
        )
        DropdownMenu(
            expanded = open,
            onDismissRequest = { onOpenChange(false) },
            shape = RoundedCornerShape(GlassDims.CardRadius),
            containerColor = g.dialog,
            shadowElevation = 0.dp,
            tonalElevation = 0.dp,
            border = androidx.compose.foundation.BorderStroke(1.dp, g.softBorder),
            offset = DpOffset(0.dp, 6.dp)
        ) {
            options.forEachIndexed { i, (text, filter) ->
                if (i == 5) HorizontalDivider(color = g.divider, modifier = Modifier.padding(vertical = 4.dp))
                val isSelected = filter == selectedFilter
                DropdownMenuItem(
                    text = {
                        Text(
                            text,
                            color = g.textPrimary,
                            style = if (isSelected) AppType.bodyStrong else AppType.body
                        )
                    },
                    trailingIcon = if (isSelected) {
                        { Icon(Icons.Rounded.Check, null, tint = g.textPrimary) }
                    } else null,
                    onClick = {
                        onOpenChange(false)
                        onFilterSelected(filter)
                    }
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Summary, headers, rows
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun TransactionsSummaryCard(
    title: String,
    count: Int,
    total: Double,
    currencySymbol: String,
    modifier: Modifier = Modifier
) {
    val g = LocalGlass.current
    GlassCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, color = g.textPrimary, style = AppType.titleMd, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    if (count == 1) "1 transaction" else "$count transactions",
                    color = g.textSecondary,
                    style = AppType.caption
                )
            }
            AnimatedAmountText(
                amount = total,
                format = { DashboardViewModel.formatAmount(it, currencySymbol) },
                style = AppType.display,
                color = g.textPrimary
            )
        }
    }
}

@Composable
private fun DayHeader(label: String, total: String, modifier: Modifier = Modifier) {
    val g = LocalGlass.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = AppType.sectionLabel, color = g.textSecondary, modifier = Modifier.weight(1f))
        Text(total, style = AppType.labelMd, color = g.textPrimary)
    }
}

/**
 * One transaction as the design's glass pill: 40dp round category badge, name / category / note,
 * amount on the right. Tap or swipe right to edit; swipe left reveals the danger "Delete" action
 * (asks to confirm).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TransactionRow(
    expense: Expense,
    categories: List<ExpenseCategory>,
    currencySymbol: String,
    onDelete: (String) -> Unit,
    onEdit: (Expense) -> Unit,
    modifier: Modifier = Modifier,
) {
    val g = LocalGlass.current
    val category = remember(expense.categoryId, categories) {
        categories.find { it.id == expense.categoryId } ?: ExpenseCategory(displayName = "Unknown", emoji = "💰")
    }
    val categoryColor = remember(category.colorHex) { parseCategoryColor(category.colorHex) }
    val shape = RoundedCornerShape(50)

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

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier.semantics {
            customActions = listOf(
                CustomAccessibilityAction("Edit") { onEdit(expense); true },
                CustomAccessibilityAction("Delete") { onDelete(expense.id); true }
            )
        },
        backgroundContent = {
            val direction = dismissState.dismissDirection
            val isDelete = direction == SwipeToDismissBoxValue.EndToStart
            val active = direction != SwipeToDismissBoxValue.Settled
            val fill by animateColorAsState(
                when {
                    !active -> Color.Transparent
                    isDelete -> g.danger
                    else -> g.primaryContainer
                }, tween(120), label = "swipeFill"
            )
            val fg = if (isDelete) g.onDanger else g.textPrimary
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
                    .background(fill),
                contentAlignment = if (isDelete) Alignment.CenterEnd else Alignment.CenterStart
            ) {
                if (active) {
                    Column(
                        modifier = Modifier
                            .width(84.dp)
                            .fillMaxHeight()
                            .graphicsLayer {
                                val p = dismissState.progress.coerceIn(0f, 1f)
                                alpha = (p * 3f).coerceAtMost(1f)
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
                    ) {
                        Icon(
                            if (isDelete) Icons.Rounded.Delete else Icons.Rounded.Edit,
                            contentDescription = null,
                            tint = fg,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(if (isDelete) "Delete" else "Edit", color = fg, style = AppType.labelMd)
                    }
                }
            }
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .glass(g, shape)
                .bounceClick(pressedScale = 0.98f, onClickLabel = "Edit expense") { onEdit(expense) }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(g.categoryTint(categoryColor))
                    .border(1.dp, categoryColor.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(category.emoji, fontSize = 18.sp)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    expense.expenseName,
                    color = g.textPrimary,
                    style = AppType.bodyStrong,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    category.displayName,
                    color = g.textSecondary,
                    style = AppType.caption,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (expense.comment.isNotBlank()) {
                    Text(
                        expense.comment,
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
                maxLines = 1,
                modifier = Modifier.padding(end = 4.dp)
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Grouping
// ─────────────────────────────────────────────────────────────────────────────

private class DayGroup(val dayStart: Long, val label: String, val expenses: List<Expense>, val total: Double)

/** Groups by calendar day (newest first): "Today", "Yesterday", then "1 Dec 2026". */
private fun groupExpensesByDay(expenses: List<Expense>): List<DayGroup> {
    val dateFormat = SimpleDateFormat("d MMM yyyy", Locale.getDefault())
    val cal = Calendar.getInstance()
    fun dayStartOf(millis: Long): Long {
        cal.timeInMillis = millis
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }
    val todayStart = dayStartOf(System.currentTimeMillis())
    val yesterdayStart = dayStartOf(todayStart - 1)

    return expenses
        .groupBy { dayStartOf(it.date.toDate().time) }
        .toSortedMap(compareByDescending { it })
        .map { (start, list) ->
            val label = when (start) {
                todayStart -> "Today"
                yesterdayStart -> "Yesterday"
                else -> dateFormat.format(Date(start))
            }
            DayGroup(start, label, list, list.sumOf { it.amount })
        }
}
