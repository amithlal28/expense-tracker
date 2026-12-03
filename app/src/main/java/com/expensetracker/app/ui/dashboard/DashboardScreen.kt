package com.expensetracker.app.ui.dashboard

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TableRows
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import com.expensetracker.app.data.model.Expense
import com.expensetracker.app.data.repository.ExpenseFilter
import com.expensetracker.app.ui.components.ChartLegend
import com.expensetracker.app.ui.components.DonutChart
import com.expensetracker.app.ui.components.DonutSegment
import com.expensetracker.app.ui.components.ExpenseCard
import com.expensetracker.app.ui.components.FilterChipRow
import com.expensetracker.app.ui.components.LegendItem
import com.expensetracker.app.ui.components.LiquidGlassDock
import com.expensetracker.app.ui.components.PeriodMenu
import com.expensetracker.app.ui.components.glass.AdaptiveContent
import com.expensetracker.app.ui.components.glass.AnimatedAmountText
import com.expensetracker.app.ui.components.glass.GlassAlertDialog
import com.expensetracker.app.ui.components.glass.GlassCard
import com.expensetracker.app.ui.components.glass.GlassDims
import com.expensetracker.app.ui.components.glass.GlassIconButton
import com.expensetracker.app.ui.components.glass.GlassLevel
import com.expensetracker.app.ui.components.glass.GlassSnackbarHost
import com.expensetracker.app.ui.components.glass.GradientAvatar
import com.expensetracker.app.ui.components.glass.GradientRing
import com.expensetracker.app.ui.components.glass.LiquidProgressBar
import com.expensetracker.app.ui.components.glass.LiquidSegmentedControl
import com.expensetracker.app.ui.components.glass.bounceClick
import com.expensetracker.app.ui.components.glass.glass
import com.expensetracker.app.ui.components.glass.rememberRevealWindow
import com.expensetracker.app.ui.components.glass.staggerIn
import com.expensetracker.app.ui.theme.AppType
import com.expensetracker.app.ui.theme.LocalGlass
import com.expensetracker.app.ui.theme.parseCategoryColor
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** The summary card's period tabs ARE the dashboard period (same filter the chips/content use). */
private val HeroPeriods = listOf(
    ExpenseFilter.TODAY to "Today",
    ExpenseFilter.THIS_WEEK to "Week",
    ExpenseFilter.THIS_MONTH to "Month",
    ExpenseFilter.THIS_YEAR to "Year",
    ExpenseFilter.ALL_TIME to "All",
)

/** Half the design's 12dp list gap above and below each list item. */
private val ItemGap = GlassDims.CardGap / 2

private data class ViewTab(val mode: ViewMode, val icon: ImageVector, val label: String)

private val ViewTabs = listOf(
    ViewTab(ViewMode.CHART, Icons.Rounded.PieChart, "Chart view"),
    ViewTab(ViewMode.LIST, Icons.Rounded.ViewAgenda, "List view"),
    ViewTab(ViewMode.TABLE, Icons.Rounded.TableRows, "Table view"),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onSignOut: () -> Unit,
    onManageCategories: () -> Unit,
    onNavigateToTransactions: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToBudgetDetails: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val g = LocalGlass.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showAddSheet by rememberSaveable { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showMonthPicker by rememberSaveable { mutableStateOf(false) }
    var showDateRangePicker by rememberSaveable { mutableStateOf(false) }
    var expenseToDelete by rememberSaveable { mutableStateOf<String?>(null) }
    var showSearchPeriodMenu by remember { mutableStateOf(false) }
    val reveal = rememberRevealWindow()
    // Re-opens the entrance window whenever the content mode changes (chart ↔ list ↔ table ↔
    // search) and whenever the search query changes, so newly shown rows cascade in too.
    val modeReveal = key(uiState.viewMode) { rememberRevealWindow() }
    val searchReveal = key(uiState.searchQuery) { rememberRevealWindow() }
    val contentReveal = reveal || modeReveal
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val isSearch = uiState.viewMode == ViewMode.SEARCH

    // The browse mode (chart / list / table) to return to when search closes.
    var browseMode by rememberSaveable { mutableStateOf(ViewMode.CHART) }
    LaunchedEffect(uiState.viewMode) {
        if (uiState.viewMode != ViewMode.SEARCH) browseMode = uiState.viewMode
    }
    val exitSearch: () -> Unit = {
        viewModel.updateSearchQuery("")
        viewModel.setViewMode(browseMode)
    }
    BackHandler(enabled = isSearch) { exitSearch() }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearError()
        }
    }

    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            showAddSheet = false
            snackbarHostState.showSnackbar("Expense saved successfully!")
            viewModel.clearSaveSuccess()
        }
    }

    val startEdit: (Expense) -> Unit = {
        viewModel.updateDraftExpense(
            name = it.expenseName,
            amount = it.amount.toString(),
            categoryId = it.categoryId,
            date = it.date.toDate().time,
            comment = it.comment,
            expenseId = it.id
        )
        showAddSheet = true
    }
    // Widget / launcher shortcut: open a fresh add sheet with the tapped category picked.
    val quickAdd = com.expensetracker.app.widget.QuickLaunch.pending
    LaunchedEffect(quickAdd, uiState.categories) {
        if (quickAdd != null && (quickAdd.categoryId == null || uiState.categories.isNotEmpty())) {
            com.expensetracker.app.widget.QuickLaunch.pending = null
            if (isSearch) exitSearch()
            viewModel.updateDraftExpense(
                name = "",
                amount = "",
                categoryId = quickAdd.categoryId?.takeIf { id -> uiState.categories.any { it.id == id } },
                date = System.currentTimeMillis(),
                comment = "",
                expenseId = null
            )
            showAddSheet = true
        }
    }
    val onPeriodFilter: (ExpenseFilter) -> Unit = { filter ->
        when (filter) {
            ExpenseFilter.SELECT_MONTH -> showMonthPicker = true
            ExpenseFilter.CUSTOM_PERIOD -> showDateRangePicker = true
            else -> viewModel.loadFilteredExpenses(filter)
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { GlassSnackbarHost(snackbarHostState, bottomOffset = 96.dp) },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            AdaptiveContent {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        color = g.primary,
                        strokeWidth = 3.dp,
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(if (isSearch) Modifier.imePadding() else Modifier),
                        contentPadding = PaddingValues(bottom = GlassDims.DockClearance + navBottom),
                        verticalArrangement = Arrangement.Top
                    ) {
                        // ── Header ──
                        item(key = "header", contentType = "header") {
                            Header(
                                userName = uiState.userName,
                                userPhotoUrl = uiState.userPhotoUrl,
                                onOpenSettings = onNavigateToSettings,
                                modifier = Modifier
                                    .statusBarsPadding()
                                    .staggerIn(0, reveal)
                            )
                        }

                        // ── Summary: period tabs (= dashboard period) + total + budget ──
                        item(key = "hero", contentType = "hero") {
                            SummaryCard(
                                selectedFilter = uiState.selectedFilter,
                                summaryTotals = uiState.summaryTotals,
                                totalAmount = uiState.totalAmount,
                                customStartDate = uiState.customStartDate,
                                customEndDate = uiState.customEndDate,
                                budgetRemaining = uiState.budgetRemaining,
                                budgetTotal = uiState.budgetTotal,
                                budgetSpentRatio = uiState.budgetSpentRatio,
                                budgetDaysUntilReset = uiState.budgetDaysUntilReset,
                                currencySymbol = uiState.currencySymbol,
                                onPeriodSelected = { viewModel.loadFilteredExpenses(it) },
                                onBudgetClick = onNavigateToBudgetDetails,
                                modifier = Modifier
                                    .padding(horizontal = GlassDims.Gutter)
                                    .staggerIn(1, reveal)
                            )
                        }

                        if (!isSearch) {
                            // ── "Spending" header + view toggle ──
                            item(key = "section", contentType = "section") {
                                SpendingHeader(
                                    viewMode = uiState.viewMode,
                                    onSelect = { viewModel.setViewMode(it) },
                                    modifier = Modifier
                                        .padding(start = GlassDims.Gutter, end = GlassDims.Gutter, top = GlassDims.SectionGap)
                                        .staggerIn(2, reveal)
                                )
                            }

                            // ── Filters ──
                            item(key = "filters", contentType = "filters") {
                                FilterChipRow(
                                    selectedFilter = uiState.selectedFilter,
                                    customStartDate = uiState.customStartDate,
                                    customEndDate = uiState.customEndDate,
                                    selectedCategoryFilters = uiState.selectedCategoryFilters,
                                    categories = uiState.categories,
                                    onFilterSelected = onPeriodFilter,
                                    onCategorySelected = { viewModel.filterByCategory(it) },
                                    modifier = Modifier
                                        .padding(top = 12.dp, bottom = ItemGap)
                                        .staggerIn(3, reveal)
                                )
                            }
                        }

                        // ── Content ──
                        when (uiState.viewMode) {
                            ViewMode.CHART -> item(key = "chart", contentType = "chart") {
                                if (uiState.categoryTotals.isEmpty()) {
                                    NoExpenses(
                                        onAdd = { showAddSheet = true },
                                        modifier = Modifier
                                            .padding(horizontal = GlassDims.Gutter, vertical = ItemGap)
                                            .animateItem()
                                            .staggerIn(4, contentReveal)
                                    )
                                } else {
                                    ChartCard(
                                        categoryTotals = uiState.categoryTotals,
                                        totalAmount = uiState.totalAmount,
                                        currencySymbol = uiState.currencySymbol,
                                        modifier = Modifier
                                            .padding(horizontal = GlassDims.Gutter, vertical = ItemGap)
                                            .animateItem()
                                            .staggerIn(4, contentReveal)
                                    )
                                }
                            }

                            ViewMode.LIST -> {
                                if (uiState.expenses.isEmpty()) {
                                    item(key = "empty_list") {
                                        NoExpenses(
                                            onAdd = { showAddSheet = true },
                                            modifier = Modifier
                                                .padding(horizontal = GlassDims.Gutter, vertical = ItemGap)
                                                .animateItem()
                                                .staggerIn(4, contentReveal)
                                        )
                                    }
                                } else {
                                    itemsIndexed(
                                        items = uiState.expenses,
                                        key = { _, e -> e.id },
                                        contentType = { _, _ -> "expense" }
                                    ) { index, expense ->
                                        ExpenseCard(
                                            expense = expense,
                                            categories = uiState.categories,
                                            onDelete = { expenseToDelete = it },
                                            onEdit = startEdit,
                                            currencySymbol = uiState.currencySymbol,
                                            modifier = Modifier
                                                .padding(horizontal = GlassDims.Gutter, vertical = ItemGap)
                                                .animateItem()
                                                .staggerIn(index + 4, contentReveal)
                                        )
                                    }
                                }
                            }

                            ViewMode.TABLE -> {
                                if (uiState.expenses.isEmpty()) {
                                    item(key = "empty_table") {
                                        NoExpenses(
                                            onAdd = { showAddSheet = true },
                                            modifier = Modifier
                                                .padding(horizontal = GlassDims.Gutter, vertical = ItemGap)
                                                .animateItem()
                                                .staggerIn(4, contentReveal)
                                        )
                                    }
                                } else {
                                    item(key = "table_header", contentType = "table_header") {
                                        // Rows sit flush under the header (one card, no gaps inside).
                                        TableViewHeader(
                                            Modifier
                                                .padding(start = GlassDims.Gutter, end = GlassDims.Gutter, top = ItemGap)
                                                .animateItem()
                                                .staggerIn(4, contentReveal)
                                        )
                                    }
                                    itemsIndexed(
                                        items = uiState.expenses,
                                        key = { _, e -> "table_${e.id}" },
                                        contentType = { _, _ -> "table_row" }
                                    ) { index, expense ->
                                        TableViewRow(
                                            expense = expense,
                                            categories = uiState.categories,
                                            isLast = index == uiState.expenses.lastIndex,
                                            currencySymbol = uiState.currencySymbol,
                                            modifier = Modifier
                                                .padding(horizontal = GlassDims.Gutter)
                                                .animateItem()
                                                .staggerIn(index + 5, contentReveal)
                                        )
                                    }
                                }
                            }

                            ViewMode.SEARCH -> {
                                item(key = "search_field", contentType = "search_field") {
                                    SearchField(
                                        query = uiState.searchQuery,
                                        onQueryChange = { viewModel.updateSearchQuery(it) },
                                        onClear = {
                                            if (uiState.searchQuery.isNotEmpty()) viewModel.updateSearchQuery("")
                                            else exitSearch()
                                        },
                                        modifier = Modifier
                                            .padding(start = GlassDims.Gutter, end = GlassDims.Gutter, top = GlassDims.SectionGap)
                                            .animateItem()
                                            .staggerIn(2, contentReveal)
                                    )
                                }

                                val query = uiState.searchQuery.trim().lowercase()
                                val results = if (query.isEmpty()) emptyList() else uiState.expenses.filter {
                                    it.expenseName.lowercase().contains(query) ||
                                        it.amount.toString().contains(query) ||
                                        (it.comment?.lowercase()?.contains(query) ?: false)
                                }

                                when {
                                    query.isEmpty() -> item(key = "search_hint") {
                                        SearchHint(
                                            modifier = Modifier
                                                .padding(start = GlassDims.Gutter, end = GlassDims.Gutter, top = 16.dp)
                                                .animateItem()
                                                .staggerIn(3, contentReveal)
                                        )
                                    }
                                    results.isEmpty() -> item(key = "search_none") {
                                        HomeEmptyState(
                                            icon = Icons.Rounded.SearchOff,
                                            title = "No matches for '${uiState.searchQuery.trim()}'",
                                            subtitle = "Try another keyword or switch to a wider period filter",
                                            actionText = "Change period filter",
                                            primaryAction = false,
                                            onAction = { showSearchPeriodMenu = true },
                                            actionOverlay = {
                                                PeriodMenu(
                                                    expanded = showSearchPeriodMenu,
                                                    onDismiss = { showSearchPeriodMenu = false },
                                                    selectedFilter = uiState.selectedFilter,
                                                    customStartDate = uiState.customStartDate,
                                                    customEndDate = uiState.customEndDate,
                                                    onFilterSelected = onPeriodFilter
                                                )
                                            },
                                            modifier = Modifier
                                                .padding(start = GlassDims.Gutter, end = GlassDims.Gutter, top = 16.dp)
                                                .animateItem()
                                        )
                                    }
                                    else -> {
                                        item(key = "search_count", contentType = "search_count") {
                                            SearchResultsHeader(
                                                count = results.size,
                                                total = results.sumOf { it.amount },
                                                selectedFilter = uiState.selectedFilter,
                                                customStartDate = uiState.customStartDate,
                                                customEndDate = uiState.customEndDate,
                                                currencySymbol = uiState.currencySymbol,
                                                modifier = Modifier
                                                    .padding(start = GlassDims.Gutter + 4.dp, end = GlassDims.Gutter + 4.dp, top = 12.dp, bottom = 8.dp)
                                                    .animateItem()
                                            )
                                        }
                                        itemsIndexed(
                                            items = results,
                                            key = { _, e -> "search_${e.id}" },
                                            contentType = { _, _ -> "search_result" }
                                        ) { index, expense ->
                                            ExpenseCard(
                                                expense = expense,
                                                categories = uiState.categories,
                                                onDelete = { expenseToDelete = it },
                                                onEdit = startEdit,
                                                currencySymbol = uiState.currencySymbol,
                                                highlightQuery = uiState.searchQuery.trim(),
                                                modifier = Modifier
                                                    .padding(horizontal = GlassDims.Gutter, vertical = 4.dp)
                                                    .animateItem()
                                                    .staggerIn(index, searchReveal)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // ── Floating bottom bar (centred in the content column on tablets) ──
                    LiquidGlassDock(
                        onSearchClick = {
                            if (isSearch) exitSearch() else viewModel.setViewMode(ViewMode.SEARCH)
                        },
                        onAddClick = { showAddSheet = true },
                        onTransactionsClick = onNavigateToTransactions,
                        searchActive = isSearch,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                    )
                }
            }

            // ── Status-bar scrim: Home has no top bar, so content scrolling up fades out under
            // the status bar instead of colliding with the system icons. Full-bleed width. ──
            StatusBarScrim(Modifier.align(Alignment.TopCenter))
        }
    }

    // ── Delete confirmation ──
    if (expenseToDelete != null) {
        GlassAlertDialog(
            title = "Delete expense?",
            message = "Are you sure you want to delete this expense? This action cannot be undone.",
            confirmText = "Delete",
            destructive = true,
            onConfirm = {
                expenseToDelete?.let { viewModel.deleteExpense(it) }
                expenseToDelete = null
            },
            onDismiss = { expenseToDelete = null }
        )
    }

    // ── Add / edit sheet ──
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
            },
            selectedMonthStart = if (uiState.selectedFilter == ExpenseFilter.SELECT_MONTH) uiState.customStartDate else null
        )
    }

    if (showDateRangePicker) {
        CustomPeriodDialog(
            onDismiss = { showDateRangePicker = false },
            onConfirm = { start, end ->
                viewModel.setCustomDateRange(start, end, isMonthSelection = false)
                showDateRangePicker = false
            },
            initialStart = if (uiState.selectedFilter == ExpenseFilter.CUSTOM_PERIOD) uiState.customStartDate else null,
            initialEnd = if (uiState.selectedFilter == ExpenseFilter.CUSTOM_PERIOD) uiState.customEndDate else null
        )
    }
}

// ═══════════════════════════════════════════════════════════
// Status-bar scrim
// ═══════════════════════════════════════════════════════════

@Composable
private fun StatusBarScrim(modifier: Modifier = Modifier) {
    val g = LocalGlass.current
    val solid = g.base.copy(alpha = 0.92f)
    Column(modifier.fillMaxWidth()) {
        Spacer(
            Modifier
                .fillMaxWidth()
                .windowInsetsTopHeight(WindowInsets.statusBars)
                .background(solid)
        )
        Spacer(
            Modifier
                .fillMaxWidth()
                .height(14.dp)
                .background(Brush.verticalGradient(listOf(solid, solid.copy(alpha = 0f))))
        )
    }
}

// ═══════════════════════════════════════════════════════════
// Header: avatar · greeting + first name · Settings
// ═══════════════════════════════════════════════════════════

@Composable
private fun Header(
    userName: String,
    userPhotoUrl: String?,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val g = LocalGlass.current
    val firstName = remember(userName) { userName.trim().substringBefore(' ').ifBlank { "there" } }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = GlassDims.Gutter, end = GlassDims.Gutter, top = 8.dp, bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GradientAvatar(name = userName, photoUrl = userPhotoUrl, size = 44.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("${DashboardViewModel.getGreeting()},", color = g.textSecondary, style = AppType.caption)
            Text(
                firstName,
                color = g.textPrimary,
                style = AppType.titleLg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() }
            )
        }
        GlassIconButton(
            icon = Icons.Rounded.Settings,
            contentDescription = "Settings",
            onClick = onOpenSettings,
            level = GlassLevel.Regular
        )
    }
}

// ═══════════════════════════════════════════════════════════
// Summary card: period tabs (drive the dashboard filter) + total + budget ring/bar
// ═══════════════════════════════════════════════════════════

@Composable
private fun SummaryCard(
    selectedFilter: ExpenseFilter,
    summaryTotals: Map<ExpenseFilter, Double>,
    totalAmount: Double,
    customStartDate: Long?,
    customEndDate: Long?,
    budgetRemaining: Double?,
    budgetTotal: Double?,
    budgetSpentRatio: Float,
    budgetDaysUntilReset: Int,
    currencySymbol: String,
    onPeriodSelected: (ExpenseFilter) -> Unit,
    onBudgetClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val g = LocalGlass.current
    val monthFormatter = remember { java.text.SimpleDateFormat("MMM yyyy", Locale.getDefault()) }
    val dayFormatter = remember { java.text.SimpleDateFormat("d MMM", Locale.getDefault()) }
    // -1 hides the pill while a month / custom range (picked from the filter chip) is active.
    val periodIndex = HeroPeriods.indexOfFirst { it.first == selectedFilter }
    val periodLabel = when (selectedFilter) {
        ExpenseFilter.TODAY -> "Spent today"
        ExpenseFilter.THIS_WEEK -> "Spent this week"
        ExpenseFilter.THIS_MONTH -> "Spent this month"
        ExpenseFilter.THIS_YEAR -> "Spent this year"
        ExpenseFilter.ALL_TIME -> "Spent all time"
        ExpenseFilter.SELECT_MONTH ->
            customStartDate?.let { "Spent in ${monthFormatter.format(java.util.Date(it))}" } ?: "Spent in selected month"
        ExpenseFilter.CUSTOM_PERIOD ->
            if (customStartDate != null && customEndDate != null) {
                "Spent ${dayFormatter.format(java.util.Date(customStartDate))} – ${dayFormatter.format(java.util.Date(customEndDate))}"
            } else "Spent in selected period"
    }
    val heroAmount = if (periodIndex >= 0) summaryTotals[selectedFilter] ?: 0.0 else totalAmount
    val hasBudget = budgetRemaining != null && budgetTotal != null

    GlassCard(modifier = modifier.fillMaxWidth()) {
        LiquidSegmentedControl(
            items = HeroPeriods,
            selectedIndex = periodIndex,
            onSelect = { onPeriodSelected(HeroPeriods[it].first) },
            modifier = Modifier.fillMaxWidth(),
            height = GlassDims.SegmentHeight
        ) { (_, label), selected ->
            Text(
                label,
                color = if (selected) g.textPrimary else g.textSecondary,
                style = if (selected) AppType.labelMd else AppType.caption,
                maxLines = 1
            )
        }

        Spacer(Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                AnimatedContent(
                    targetState = periodLabel,
                    transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(120)) },
                    label = "periodLabel"
                ) { text ->
                    Text(
                        text,
                        color = g.textSecondary,
                        style = AppType.sectionLabel,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                AnimatedAmountText(
                    amount = heroAmount,
                    format = { DashboardViewModel.formatAmount(it, currencySymbol) },
                    style = AppType.display,
                    color = g.textPrimary,
                    durationMillis = 750
                )
            }
            if (budgetRemaining != null && budgetTotal != null) {
                BudgetRing(
                    remaining = budgetRemaining,
                    spentRatio = budgetSpentRatio,
                    currencySymbol = currencySymbol,
                    onClick = onBudgetClick
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        if (hasBudget && budgetRemaining != null && budgetTotal != null) {
            val over = budgetRemaining < 0
            val spent = budgetTotal - budgetRemaining
            val barColor = when {
                over || budgetSpentRatio > 1f -> g.danger
                budgetSpentRatio > 0.8f -> g.warning
                else -> g.primary
            }
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .bounceClick(pressedScale = 0.99f, onClickLabel = "Open budget", onClick = onBudgetClick),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LiquidProgressBar(
                    fraction = budgetSpentRatio,
                    colors = listOf(barColor, barColor),
                    height = 8.dp,
                    trackColor = g.softFill
                )
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${DashboardViewModel.formatAmountShort(spent, currencySymbol)} of ${DashboardViewModel.formatAmountShort(budgetTotal, currencySymbol)} budget",
                        color = g.textSecondary,
                        style = AppType.caption,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        if (over) "Overspent by ${DashboardViewModel.formatAmountShort(-budgetRemaining, currencySymbol)}"
                        else "$budgetDaysUntilReset day${if (budgetDaysUntilReset != 1) "s" else ""} left",
                        color = if (over) g.danger else g.textSecondary,
                        style = if (over) AppType.labelMd else AppType.caption,
                        maxLines = 1
                    )
                }
            }
        } else {
            // No budget yet → call to action (opens budget setup, as before).
            val ctaShape = RoundedCornerShape(GlassDims.FieldRadius)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .glass(g, ctaShape, GlassLevel.Soft)
                    .bounceClick(pressedScale = 0.98f, onClickLabel = "Set up budget", onClick = onBudgetClick)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(Icons.Rounded.AccountBalanceWallet, null, tint = g.textPrimary, modifier = Modifier.size(20.dp))
                Column(Modifier.weight(1f)) {
                    Text("Set a monthly budget", color = g.textPrimary, style = AppType.labelLg)
                    Text("Track what's left at a glance", color = g.textSecondary, style = AppType.caption)
                }
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = g.textSecondary, modifier = Modifier.size(18.dp))
            }
        }
    }
}

/** Compact budget ring (design: 84dp, 7dp stroke): what's left of the month's budget. */
@Composable
private fun BudgetRing(
    remaining: Double,
    spentRatio: Float,
    currencySymbol: String,
    onClick: () -> Unit,
) {
    val g = LocalGlass.current
    val over = remaining < 0
    val leftText = DashboardViewModel.formatAmountShort(kotlin.math.abs(remaining), currencySymbol)
    val ringColor = when {
        over -> g.danger
        spentRatio > 0.8f -> g.warning
        else -> g.primary
    }
    Box(
        modifier = Modifier
            .size(84.dp)
            .glass(g, CircleShape, GlassLevel.Soft)
            .bounceClick(onClickLabel = "Open budget", onClick = onClick)
            .semantics { contentDescription = "Monthly budget, $leftText ${if (over) "over" else "left"}" },
        contentAlignment = Alignment.Center
    ) {
        GradientRing(
            progress = if (over) 1f else (1f - spentRatio).coerceIn(0f, 1f),
            colors = listOf(ringColor, ringColor),
            strokeWidth = 7.dp,
            trackColor = g.track,
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(leftText, color = if (over) g.danger else g.textPrimary, style = AppType.labelMd, maxLines = 1)
                Text(if (over) "over" else "left", color = g.textSecondary, style = AppType.labelSm, maxLines = 1)
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════
// "Spending" header + chart / list / table toggle
// ═══════════════════════════════════════════════════════════

@Composable
private fun SpendingHeader(
    viewMode: ViewMode,
    onSelect: (ViewMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val g = LocalGlass.current
    val shape = RoundedCornerShape(GlassDims.FieldRadius)
    val tabShape = RoundedCornerShape(GlassDims.BadgeRadius)
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            "Spending",
            color = g.textPrimary,
            style = AppType.titleLg,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() }
        )
        Row(
            modifier = Modifier
                .glass(g, shape)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ViewTabs.forEach { tab ->
                val isSelected = tab.mode == viewMode
                val bg by animateColorAsState(if (isSelected) g.primaryContainer else Color.Transparent, tween(120), label = "viewTabBg")
                val fg by animateColorAsState(if (isSelected) g.primary else g.textSecondary, tween(120), label = "viewTabFg")
                Box(
                    modifier = Modifier
                        .size(width = 36.dp, height = 32.dp)
                        .clip(tabShape)
                        .background(bg)
                        .bounceClick(pressedScale = 0.92f, role = Role.Tab, onClickLabel = tab.label) { onSelect(tab.mode) }
                        .semantics {
                            selected = isSelected
                            contentDescription = tab.label
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(tab.icon, contentDescription = null, tint = fg, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════
// Chart card: interactive donut + category breakdown
// ═══════════════════════════════════════════════════════════

@Composable
private fun ChartCard(
    categoryTotals: List<CategoryTotal>,
    totalAmount: Double,
    currencySymbol: String,
    modifier: Modifier = Modifier,
) {
    val g = LocalGlass.current
    var selected by remember(categoryTotals) { mutableStateOf<Int?>(null) }
    val segments = remember(categoryTotals) {
        categoryTotals.map { DonutSegment(it.category.displayName, it.total.toFloat(), parseCategoryColor(it.category.colorHex)) }
    }
    val legend = remember(categoryTotals, currencySymbol) {
        categoryTotals.map {
            LegendItem(
                label = it.category.displayName,
                emoji = it.category.emoji,
                color = parseCategoryColor(it.category.colorHex),
                amountText = DashboardViewModel.formatAmount(it.total, currencySymbol),
                percentage = it.percentage,
                fraction = (it.percentage / 100f).coerceIn(0.02f, 1f)
            )
        }
    }
    val count = categoryTotals.size

    GlassCard(modifier = modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "$count ${if (count == 1) "category" else "categories"}",
                color = g.textSecondary,
                style = AppType.sectionLabel,
                modifier = Modifier.weight(1f)
            )
            Text(
                if (selected == null) "Tap a slice to inspect" else "Tap again to reset",
                color = g.textSecondary,
                style = AppType.caption
            )
        }
        Spacer(Modifier.height(16.dp))

        // Donut beside the breakdown when there is room (tablets, landscape); stacked on phones.
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val wide = maxWidth >= 460.dp
            val donut: @Composable () -> Unit = {
                DonutChart(
                    segments = segments,
                    selectedIndex = selected,
                    onSelect = { selected = it },
                    size = 168.dp,
                    strokeWidth = 18.dp
                ) {
                    DonutCenter(
                        selected = selected,
                        categoryTotals = categoryTotals,
                        totalAmount = totalAmount,
                        currencySymbol = currencySymbol,
                    )
                }
            }
            val list: @Composable (Modifier) -> Unit = { m ->
                ChartLegend(items = legend, selectedIndex = selected, onSelect = { selected = it }, modifier = m)
            }
            if (wide) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    donut()
                    list(Modifier.weight(1f))
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    donut()
                    Spacer(Modifier.height(16.dp))
                    list(Modifier.fillMaxWidth())
                }
            }
        }
    }
}

/** The donut's 92dp recessed centre disc: Total, or the focused category · share and amount. */
@Composable
private fun DonutCenter(
    selected: Int?,
    categoryTotals: List<CategoryTotal>,
    totalAmount: Double,
    currencySymbol: String,
) {
    val g = LocalGlass.current
    Box(
        modifier = Modifier
            .size(92.dp)
            .glass(g, CircleShape, GlassLevel.Soft),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = selected,
            transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(120)) },
            label = "donutCenter"
        ) { idx ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 8.dp)
            ) {
                val ct = idx?.let { categoryTotals.getOrNull(it) }
                val label = if (ct == null) "Total" else {
                    val pct = if (ct.percentage > 0f && ct.percentage < 1f) "<1" else ct.percentage.toInt().toString()
                    "${ct.category.displayName} · $pct%"
                }
                Text(
                    label,
                    color = g.textSecondary,
                    style = AppType.labelSm,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Text(
                    DashboardViewModel.formatAmountShort(ct?.total ?: totalAmount, currencySymbol),
                    color = g.textPrimary,
                    style = AppType.titleLg,
                    maxLines = 1
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════
// Empty states
// ═══════════════════════════════════════════════════════════

@Composable
private fun NoExpenses(onAdd: () -> Unit, modifier: Modifier = Modifier) {
    HomeEmptyState(
        icon = Icons.AutoMirrored.Rounded.ReceiptLong,
        title = "No expenses yet",
        subtitle = "Add your first expense or change the filters",
        actionText = "Add expense",
        actionIcon = Icons.Rounded.Add,
        primaryAction = true,
        onAction = onAdd,
        modifier = modifier
    )
}

/**
 * Empty-state card (design): 56dp recessed icon circle, title-md title, muted body and a
 * 48dp action (primary, or tonal = primary container). [actionOverlay] is composed in the
 * action's Box, so a menu can anchor to the button.
 */
@Composable
private fun HomeEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionText: String,
    primaryAction: Boolean,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    actionIcon: ImageVector? = null,
    actionOverlay: @Composable () -> Unit = {},
) {
    val g = LocalGlass.current
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = GlassDims.Gutter, vertical = 32.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconCircle(icon, 56.dp, 28.dp)
            Column(
                modifier = Modifier.widthIn(max = 260.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(title, color = g.textPrimary, style = AppType.titleMd, textAlign = TextAlign.Center)
                Text(subtitle, color = g.textSecondary, style = AppType.body, textAlign = TextAlign.Center)
            }
            Box {
                val shape = RoundedCornerShape(GlassDims.FieldRadius)
                val fg = if (primaryAction) g.onPrimary else g.textPrimary
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(shape)
                        .background(if (primaryAction) g.primary else g.primaryContainer)
                        .bounceClick(pressedScale = 0.96f, onClick = onAction)
                        .padding(horizontal = if (primaryAction) 32.dp else 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (actionIcon != null) Icon(actionIcon, null, tint = fg, modifier = Modifier.size(20.dp))
                    Text(actionText, color = fg, style = AppType.labelLg)
                }
                actionOverlay()
            }
        }
    }
}

@Composable
private fun IconCircle(icon: ImageVector, size: Dp, iconSize: Dp) {
    val g = LocalGlass.current
    Box(
        modifier = Modifier
            .size(size)
            .glass(g, CircleShape, GlassLevel.Soft),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = g.textSecondary, modifier = Modifier.size(iconSize))
    }
}

// ═══════════════════════════════════════════════════════════
// Search
// ═══════════════════════════════════════════════════════════

/** Design search field: h48, radius 14, glass with a 2dp primary outline, clear button. */
@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val g = LocalGlass.current
    val shape = RoundedCornerShape(GlassDims.FieldRadius)
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .glass(g, shape)
            .border(2.dp, g.primary, shape)
            .padding(start = 12.dp, end = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(Icons.Rounded.Search, contentDescription = null, tint = g.primary, modifier = Modifier.size(20.dp))
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            textStyle = AppType.body.copy(color = g.textPrimary),
            cursorBrush = SolidColor(g.primary),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
            modifier = Modifier
                .weight(1f)
                .focusRequester(focusRequester)
                .semantics { contentDescription = "Search by name, amount or note" },
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) {
                        Text(
                            "Search by name, amount or note",
                            color = g.textSecondary,
                            style = AppType.body,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    inner()
                }
            }
        )
        // 44dp touch target around the design's 32dp clear button.
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .bounceClick(
                    pressedScale = 0.9f,
                    onClickLabel = if (query.isEmpty()) "Close search" else "Clear search",
                    onClick = onClear
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .glass(g, CircleShape, GlassLevel.Soft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.Close,
                    contentDescription = if (query.isEmpty()) "Close search" else "Clear search",
                    tint = g.textSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun SearchHint(modifier: Modifier = Modifier) {
    val g = LocalGlass.current
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = GlassDims.Gutter, vertical = 32.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconCircle(Icons.Rounded.Search, 48.dp, 24.dp)
            Text("Type to search this period", color = g.textSecondary, style = AppType.body, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun SearchResultsHeader(
    count: Int,
    total: Double,
    selectedFilter: ExpenseFilter,
    customStartDate: Long?,
    customEndDate: Long?,
    currencySymbol: String,
    modifier: Modifier = Modifier,
) {
    val g = LocalGlass.current
    val period = remember(selectedFilter, customStartDate, customEndDate) {
        val month = java.text.SimpleDateFormat("MMM yyyy", Locale.getDefault())
        val day = java.text.SimpleDateFormat("d MMM", Locale.getDefault())
        when (selectedFilter) {
            ExpenseFilter.TODAY -> "today"
            ExpenseFilter.THIS_WEEK -> "in this week"
            ExpenseFilter.THIS_MONTH -> "in this month"
            ExpenseFilter.THIS_YEAR -> "in this year"
            ExpenseFilter.ALL_TIME -> "across all time"
            ExpenseFilter.SELECT_MONTH -> customStartDate?.let { "in ${month.format(java.util.Date(it))}" } ?: "in this period"
            ExpenseFilter.CUSTOM_PERIOD ->
                if (customStartDate != null && customEndDate != null) {
                    "in ${day.format(java.util.Date(customStartDate))} – ${day.format(java.util.Date(customEndDate))}"
                } else "in this period"
        }
    }
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            "$count ${if (count == 1) "match" else "matches"} $period",
            color = g.textSecondary,
            style = AppType.sectionLabel,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Text(DashboardViewModel.formatAmount(total, currencySymbol), color = g.textSecondary, style = AppType.caption)
    }
}

// ═══════════════════════════════════════════════════════════
// Month picker (shared with Transactions)
// ═══════════════════════════════════════════════════════════

/**
 * Month picker (design "filter-month-picker"): centred glass dialog with a year switcher, a 3×4
 * month grid (selected month = primary) and Cancel. [selectedMonthStart] highlights the active
 * month (defaults to the current month).
 */
@Composable
fun MonthPickerDialog(
    onDismiss: () -> Unit,
    onMonthSelected: (Long, Long) -> Unit,
    selectedMonthStart: Long? = null,
) {
    val g = LocalGlass.current
    val highlighted = remember(selectedMonthStart) {
        java.util.Calendar.getInstance().apply { if (selectedMonthStart != null) timeInMillis = selectedMonthStart }
    }
    val highlightYear = highlighted.get(java.util.Calendar.YEAR)
    val highlightMonth = highlighted.get(java.util.Calendar.MONTH)
    var selectedYear by remember { mutableIntStateOf(highlightYear) }
    val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    val dialogShape = RoundedCornerShape(GlassDims.CardRadius)
    val tileShape = RoundedCornerShape(GlassDims.FieldRadius)

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .widthIn(max = GlassDims.MaxFormWidth)
                .fillMaxWidth()
                .clip(dialogShape)
                .background(g.dialog)
                .border(1.dp, g.borderBrush, dialogShape)
                .padding(GlassDims.Gutter),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                GlassIconButton(Icons.Rounded.ChevronLeft, "Previous year", { selectedYear-- })
                AnimatedContent(
                    targetState = selectedYear,
                    transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(120)) },
                    modifier = Modifier.weight(1f),
                    label = "year"
                ) { year ->
                    Text(
                        year.toString(),
                        color = g.textPrimary,
                        style = AppType.titleLg,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics { heading() }
                    )
                }
                GlassIconButton(Icons.Rounded.ChevronRight, "Next year", { selectedYear++ })
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                months.chunked(3).forEachIndexed { row, chunk ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        chunk.forEachIndexed { col, name ->
                            val index = row * 3 + col
                            val isSelected = selectedYear == highlightYear && index == highlightMonth
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .then(
                                        if (isSelected) Modifier
                                            .clip(tileShape)
                                            .background(g.primary)
                                        else Modifier.glass(g, tileShape, GlassLevel.Soft)
                                    )
                                    .bounceClick(pressedScale = 0.94f, onClickLabel = "Select $name $selectedYear") {
                                        val calendar = java.util.Calendar.getInstance()
                                        calendar.set(java.util.Calendar.YEAR, selectedYear)
                                        calendar.set(java.util.Calendar.MONTH, index)
                                        calendar.set(java.util.Calendar.DAY_OF_MONTH, 1)
                                        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
                                        calendar.set(java.util.Calendar.MINUTE, 0)
                                        calendar.set(java.util.Calendar.SECOND, 0)
                                        calendar.set(java.util.Calendar.MILLISECOND, 0)
                                        val start = calendar.timeInMillis

                                        calendar.set(java.util.Calendar.DAY_OF_MONTH, calendar.getActualMaximum(java.util.Calendar.DAY_OF_MONTH))
                                        calendar.set(java.util.Calendar.HOUR_OF_DAY, 23)
                                        calendar.set(java.util.Calendar.MINUTE, 59)
                                        calendar.set(java.util.Calendar.SECOND, 59)
                                        calendar.set(java.util.Calendar.MILLISECOND, 999)
                                        val end = calendar.timeInMillis

                                        onMonthSelected(start, end)
                                    }
                                    .semantics { selected = isSelected },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(name, color = if (isSelected) g.onPrimary else g.textPrimary, style = AppType.labelLg)
                            }
                        }
                    }
                }
            }

            Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.End) {
                TextAction("Cancel", enabled = true, onClick = onDismiss)
            }
        }
    }
}

/** Design text button: h48 (h44 in bars), px16, radius 14, label-lg in primary. */
@Composable
private fun TextAction(text: String, enabled: Boolean, onClick: () -> Unit, height: Dp = 48.dp) {
    val g = LocalGlass.current
    Box(
        modifier = Modifier
            .height(height)
            .clip(RoundedCornerShape(GlassDims.FieldRadius))
            .bounceClick(enabled = enabled, pressedScale = 0.96f, onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = if (enabled) g.primary else g.textTertiary, style = AppType.labelLg)
    }
}

// ═══════════════════════════════════════════════════════════
// Custom period picker (design "filter-custom-period")
// ═══════════════════════════════════════════════════════════

/**
 * Full-screen range picker: top bar (close · "Select period" · Save), "Selected range" summary
 * and a month calendar (Sunday first) where the first tap sets the start and the second the end.
 * [onConfirm] receives local start-of-day of the first day and end-of-day of the last day.
 */
@Composable
fun CustomPeriodDialog(
    onDismiss: () -> Unit,
    onConfirm: (Long, Long) -> Unit,
    initialStart: Long? = null,
    initialEnd: Long? = null,
) {
    val g = LocalGlass.current
    val zone = remember { ZoneId.systemDefault() }
    fun toEpochDay(millis: Long) = Instant.ofEpochMilli(millis).atZone(zone).toLocalDate().toEpochDay()

    var start by rememberSaveable { mutableStateOf(initialStart?.let { toEpochDay(it) }) }
    var end by rememberSaveable { mutableStateOf(if (initialStart != null) initialEnd?.let { toEpochDay(it) } else null) }
    // Shown month as "months since year 0" so it survives recreation as a plain Int.
    var shownMonth by rememberSaveable {
        val base = start?.let { LocalDate.ofEpochDay(it) } ?: LocalDate.now(zone)
        mutableIntStateOf(base.year * 12 + base.monthValue - 1)
    }
    val yearMonth = YearMonth.of(shownMonth / 12, shownMonth % 12 + 1)
    val canSave = start != null && end != null

    val dayMonth = remember { DateTimeFormatter.ofPattern("dd MMM", Locale.getDefault()) }
    val dayMonthYear = remember { DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.getDefault()) }
    val monthTitle = remember { DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()) }
    val s = start?.let { LocalDate.ofEpochDay(it) }
    val e = end?.let { LocalDate.ofEpochDay(it) }
    val summary = when {
        s != null && e != null && s == e -> s.format(dayMonthYear)
        s != null && e != null && s.year == e.year -> "${s.format(dayMonth)} – ${e.format(dayMonthYear)}"
        s != null && e != null -> "${s.format(dayMonthYear)} – ${e.format(dayMonthYear)}"
        s != null -> "${s.format(dayMonthYear)} – end date?"
        else -> "Pick a start date"
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(g.dialog),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = GlassDims.MaxContentWidth)
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                // ── Top bar ──
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = GlassDims.Gutter, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlassIconButton(
                        Icons.Rounded.Close, "Close", onDismiss,
                        modifier = Modifier.offset(x = (-8).dp)
                    )
                    Text(
                        "Select period",
                        color = g.textPrimary,
                        style = AppType.titleLg,
                        modifier = Modifier
                            .weight(1f)
                            .offset(x = (-8).dp)
                            .semantics { heading() }
                    )
                    TextAction("Save", enabled = canSave, height = 44.dp, onClick = {
                        val a = start
                        val b = end
                        if (a != null && b != null) {
                            val startMillis = LocalDate.ofEpochDay(a).atStartOfDay(zone).toInstant().toEpochMilli()
                            val endMillis = LocalDate.ofEpochDay(b).plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1
                            onConfirm(startMillis, endMillis)
                        }
                    })
                }
                HDivider()

                // ── Selected range ──
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(g.base)
                        .padding(horizontal = GlassDims.Gutter, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("Selected range", color = g.textSecondary, style = AppType.sectionLabel)
                    Text(summary, color = g.textPrimary, style = AppType.titleLg)
                }
                HDivider()

                // ── Calendar ──
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = GlassDims.Gutter, vertical = GlassDims.SectionGap),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            yearMonth.atDay(1).format(monthTitle),
                            color = g.textPrimary,
                            style = AppType.titleMd,
                            modifier = Modifier.weight(1f)
                        )
                        GlassIconButton(Icons.Rounded.ChevronLeft, "Previous month", { shownMonth-- })
                        GlassIconButton(Icons.Rounded.ChevronRight, "Next month", { shownMonth++ })
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth()) {
                            listOf("S", "M", "T", "W", "T", "F", "S").forEach { d ->
                                Text(
                                    d,
                                    color = g.textSecondary,
                                    style = AppType.caption,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(vertical = 4.dp)
                                )
                            }
                        }
                        CalendarGrid(
                            yearMonth = yearMonth,
                            start = start,
                            end = end,
                            onPick = { day ->
                                val a = start
                                when {
                                    a == null || end != null -> {
                                        start = day
                                        end = null
                                    }
                                    day < a -> start = day
                                    else -> end = day
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarGrid(
    yearMonth: YearMonth,
    start: Long?,
    end: Long?,
    onPick: (Long) -> Unit,
) {
    val g = LocalGlass.current
    val first = yearMonth.atDay(1)
    val leading = first.dayOfWeek.value % 7 // Sunday = 0
    val days = yearMonth.lengthOfMonth()
    val cells = leading + days
    val rows = (cells + 6) / 7
    val rangeShapeStart = RoundedCornerShape(topStartPercent = 50, bottomStartPercent = 50)
    val rangeShapeEnd = RoundedCornerShape(topEndPercent = 50, bottomEndPercent = 50)
    val rangeShapeBoth = RoundedCornerShape(50)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (r in 0 until rows) {
            Row(Modifier.fillMaxWidth()) {
                for (c in 0 until 7) {
                    val dayNum = r * 7 + c - leading + 1
                    if (dayNum < 1 || dayNum > days) {
                        Spacer(Modifier.weight(1f).height(40.dp))
                        continue
                    }
                    val epoch = first.plusDays((dayNum - 1).toLong()).toEpochDay()
                    val isStart = epoch == start
                    val isEnd = epoch == end
                    val isEndpoint = isStart || isEnd
                    val inRange = start != null && end != null && end != start && epoch in start..end
                    val roundLeft = isStart || c == 0 || dayNum == 1
                    val roundRight = isEnd || c == 6 || dayNum == days
                    val bandShape = when {
                        roundLeft && roundRight -> rangeShapeBoth
                        roundLeft -> rangeShapeStart
                        roundRight -> rangeShapeEnd
                        else -> null
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .then(
                                if (inRange) {
                                    if (bandShape != null) Modifier.clip(bandShape).background(g.primaryContainer)
                                    else Modifier.background(g.primaryContainer)
                                } else Modifier
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .then(
                                    when {
                                        isEndpoint -> Modifier
                                            .clip(CircleShape)
                                            .background(g.primary)
                                        inRange -> Modifier.clip(CircleShape)
                                        else -> Modifier.glass(g, CircleShape, GlassLevel.Soft)
                                    }
                                )
                                .bounceClick(pressedScale = 0.9f, onClickLabel = "Select day $dayNum") { onPick(epoch) }
                                .semantics { selected = isEndpoint || inRange },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                dayNum.toString(),
                                color = if (isEndpoint) g.onPrimary else g.textPrimary,
                                style = if (isEndpoint || inRange) AppType.labelMd else AppType.body
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HDivider() {
    Spacer(
        Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(LocalGlass.current.divider)
    )
}
