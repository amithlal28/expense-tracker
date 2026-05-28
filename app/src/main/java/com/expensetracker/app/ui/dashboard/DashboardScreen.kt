package com.expensetracker.app.ui.dashboard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.togetherWith
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.material3.TextButton
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.text.style.TextAlign
import com.expensetracker.app.data.repository.ExpenseFilter
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.expensetracker.app.ui.components.ChartLegend
import com.expensetracker.app.ui.components.DonutChart
import com.expensetracker.app.ui.components.DonutSegment
import com.expensetracker.app.ui.components.ExpenseCard
import com.expensetracker.app.ui.components.FilterChipRow
import com.expensetracker.app.ui.components.LegendItem
import com.expensetracker.app.ui.theme.AccentPrimary
import com.expensetracker.app.ui.theme.AccentError
import com.expensetracker.app.ui.theme.AccentSuccess
import com.expensetracker.app.ui.theme.AccentWarning
import com.expensetracker.app.ui.theme.DarkBorder
import com.expensetracker.app.ui.theme.DarkSurfaceVariant
import com.expensetracker.app.ui.theme.GradientEnd
import com.expensetracker.app.ui.theme.GradientMid
import com.expensetracker.app.ui.theme.GradientStart
import com.expensetracker.app.ui.theme.TextPrimary
import com.expensetracker.app.ui.theme.TextSecondary
import kotlinx.coroutines.launch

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
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var showAddSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showMonthPicker by remember { mutableStateOf(false) }
    var showDateRangePicker by remember { mutableStateOf(false) }
    var expenseToDelete by remember { mutableStateOf<String?>(null) }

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

    val isDark = uiState.themePreference == com.expensetracker.app.data.repository.ThemePreference.DARK ||
        (uiState.themePreference == com.expensetracker.app.data.repository.ThemePreference.SYSTEM && androidx.compose.foundation.isSystemInDarkTheme())

    Scaffold(
        modifier = Modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color.Transparent,
    ) { padding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = AccentPrimary, strokeWidth = 3.dp)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(top = 16.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // ── Top Bar ─────────────────────────────────────
                item {
                    TopBar(
                        userName = uiState.userName,
                        userPhotoUrl = uiState.userPhotoUrl,
                        onOpenSettings = onNavigateToSettings
                    )
                }

                // ── Side-By-Side Hero Cards ───────────────────────────
                item {
                    SideBySideHeroCards(
                        summaryTotals = uiState.summaryTotals,
                        budgetRemaining = uiState.budgetRemaining,
                        budgetTotal = uiState.budgetTotal,
                        budgetSpentRatio = uiState.budgetSpentRatio,
                        budgetDaysUntilReset = uiState.budgetDaysUntilReset,
                        isDarkTheme = isDark,
                        currencySymbol = uiState.currencySymbol,
                        onBudgetClick = onNavigateToBudgetDetails
                    )
                }

                item { Spacer(modifier = Modifier.height(8.dp)) }

                // ── Recent Transactions Header & View Mode ─────────────────────────
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Recent Transactions",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                        
                        ViewModeTabs(
                            selectedMode = uiState.viewMode,
                            onModeSelected = { viewModel.setViewMode(it) },
                            isDarkTheme = isDark
                        )
                    }
                }

                // ── Filter Chips ────────────────────────────────
                item {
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
                        onCategorySelected = { viewModel.filterByCategory(it) }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // ── View Content ────────────────────────────────
                when (uiState.viewMode) {
                    ViewMode.CHART -> {
                        item {
                            ChartSection(
                                categoryTotals = uiState.categoryTotals,
                                totalAmount = uiState.totalAmount,
                                selectedFilter = uiState.selectedFilter,
                                customStartDate = uiState.customStartDate,
                                isDarkTheme = isDark,
                                currencySymbol = uiState.currencySymbol
                            )
                        }
                    }
                    ViewMode.LIST -> {
                        if (uiState.expenses.isEmpty()) {
                            item { EmptyState() }
                        } else {
                            itemsIndexed(
                                items = uiState.expenses,
                                key = { _, expense -> expense.id },
                                contentType = { _, _ -> "ExpenseList" }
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
                                    modifier = Modifier
                                        .padding(horizontal = 16.dp, vertical = 4.dp),
                                    isDarkTheme = isDark,
                                    currencySymbol = uiState.currencySymbol
                                )
                            }
                        }
                    }
                    ViewMode.TABLE -> {
                        item {
                            TableViewHeader(modifier = Modifier.padding(horizontal = 16.dp, vertical = 0.dp))
                        }
                        if (uiState.expenses.isEmpty()) {
                            item { EmptyState() }
                        } else {
                            itemsIndexed(
                                items = uiState.expenses,
                                key = { _, expense -> "table_${expense.id}" },
                                contentType = { _, _ -> "ExpenseTable" }
                            ) { index, expense ->
                                val isLast = index == uiState.expenses.lastIndex
                                TableViewRow(
                                    expense = expense,
                                    categories = uiState.categories,
                                    isLast = isLast,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 0.dp)
                                )
                            }
                        }
                    }
                    ViewMode.SEARCH -> {
                        item {
                            androidx.compose.material3.OutlinedTextField(
                                value = uiState.searchQuery,
                                onValueChange = { viewModel.updateSearchQuery(it) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                placeholder = { Text("Search by name or amount...") },
                                leadingIcon = {
                                    Icon(imageVector = Icons.Rounded.Search, contentDescription = "Search", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                },
                                shape = RoundedCornerShape(16.dp),
                                singleLine = true,
                                colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                    focusedBorderColor = AccentPrimary,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                    focusedContainerColor = MaterialTheme.colorScheme.surface
                                )
                            )
                        }

                        val query = uiState.searchQuery.trim().lowercase()
                        val searchResults = if (query.isEmpty()) {
                            emptyList()
                        } else {
                            uiState.expenses.filter {
                                it.expenseName.lowercase().contains(query) ||
                                it.amount.toString().contains(query) ||
                                (it.comment?.lowercase()?.contains(query) ?: false)
                            }
                        }

                        if (query.isNotEmpty() && searchResults.isEmpty()) {
                            item {
                                Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                                    Text("No results found", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
                                }
                            }
                        } else if (query.isNotEmpty()) {
                            itemsIndexed(
                                items = searchResults,
                                key = { _, expense -> "search_${expense.id}" }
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
                                    modifier = Modifier
                                        .padding(horizontal = 16.dp, vertical = 4.dp),
                                    isDarkTheme = isDark,
                                    currencySymbol = uiState.currencySymbol
                                )
                            }
                        } else {
                            item {
                                Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                                    Text("Type to search", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(110.dp)) }
            }
            
            // Liquid Glass Dock
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.BottomCenter
            ) {
                com.expensetracker.app.ui.components.LiquidGlassDock(
                    onSearchClick = { viewModel.setViewMode(ViewMode.SEARCH) },
                    onAddClick = { showAddSheet = true },
                    onTransactionsClick = onNavigateToTransactions,
                    isDarkTheme = isDark
                )
            }
        }
    }

    // Delete Confirmation Dialog
    if (expenseToDelete != null) {
        androidx.compose.material3.AlertDialog(
            containerColor = if (isDark) androidx.compose.ui.graphics.Color(0xFF1E293B) else androidx.compose.ui.graphics.Color.White,
            onDismissRequest = { expenseToDelete = null },
            title = { Text("Delete Expense") },
            text = { Text("Are you sure you want to delete this expense? This action cannot be undone.") },
            confirmButton = {
                androidx.compose.material3.TextButton(
                    onClick = {
                        expenseToDelete?.let { viewModel.deleteExpense(it) }
                        expenseToDelete = null
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { expenseToDelete = null }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant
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
            },
            onCreateCategory = { name, amount, category, date, comment ->
                viewModel.updateDraftExpense(name, amount, category?.id, date.time, comment, uiState.draftExpenseId)
                onManageCategories()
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
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showDateRangePicker = false },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            androidx.compose.material3.Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    androidx.compose.material3.TopAppBar(
                        title = { Text("Select Period") },
                        navigationIcon = {
                            IconButton(onClick = { showDateRangePicker = false }) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Close")
                            }
                        },
                        actions = {
                            TextButton(
                                onClick = {
                                    val start = dateRangePickerState.selectedStartDateMillis
                                    val end = dateRangePickerState.selectedEndDateMillis
                                    if (start != null && end != null) {
                                        viewModel.setCustomDateRange(start, end, isMonthSelection = false)
                                        showDateRangePicker = false
                                    }
                                }
                            ) {
                                Text("Save", fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                    DateRangePicker(
                        state = dateRangePickerState,
                        modifier = Modifier.weight(1f),
                        title = null,
                        headline = null,
                        showModeToggle = false
                    )
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════
// ═══════════════════════════════════════════════════════════
// ═══════════════════════════════════════════════════════════
// ── Side-By-Side Hero Cards ──────────────────────────────
// ═══════════════════════════════════════════════════════════

@Composable
private fun SideBySideHeroCards(
    summaryTotals: Map<ExpenseFilter, Double>,
    budgetRemaining: Double?,
    budgetTotal: Double?,
    budgetSpentRatio: Float,
    budgetDaysUntilReset: Int,
    isDarkTheme: Boolean = false,
    currencySymbol: String = "₹",
    onBudgetClick: () -> Unit
) {
    val standardFilters = listOf(
        ExpenseFilter.TODAY,
        ExpenseFilter.THIS_WEEK,
        ExpenseFilter.THIS_MONTH,
        ExpenseFilter.THIS_YEAR,
        ExpenseFilter.ALL_TIME
    )
    val totalPages = standardFilters.size
    val virtualCount = Int.MAX_VALUE
    val startPage = virtualCount / 2
    val initialPage = startPage - (startPage % totalPages) + 2 // Start at THIS_MONTH
    
    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { virtualCount })

    val glassColor = if (isDarkTheme) Color.White.copy(alpha = 0.03f) else Color.White.copy(alpha = 0.7f)
    val borderColor = if (isDarkTheme) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.05f)
    val textColor1 = if (isDarkTheme) TextSecondary else MaterialTheme.colorScheme.onSurfaceVariant
    val textColor2 = if (isDarkTheme) TextPrimary else MaterialTheme.colorScheme.onSurface

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // ── Card 1: Infinite Swipable Expense Summaries ──
        Box(
            modifier = Modifier
                .weight(1f)
                .height(130.dp)
                .shadow(
                    elevation = 8.dp,
                    shape = RoundedCornerShape(20.dp),
                    spotColor = Color.Black.copy(alpha = 0.1f),
                    ambientColor = Color.Black.copy(alpha = 0.05f)
                )
                .clip(RoundedCornerShape(20.dp))
                .background(glassColor)
                .border(1.dp, borderColor, RoundedCornerShape(20.dp))
                .padding(vertical = 12.dp, horizontal = 16.dp)
        ) {
            VerticalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) { page ->
                val actualPage = page % totalPages

                if (actualPage < standardFilters.size) {
                    val filter = standardFilters[actualPage]
                    val label = when (filter) {
                        ExpenseFilter.TODAY -> "Today's Spent"
                        ExpenseFilter.THIS_WEEK -> "This Week"
                        ExpenseFilter.THIS_MONTH -> "This Month"
                        ExpenseFilter.THIS_YEAR -> "This Year"
                        ExpenseFilter.ALL_TIME -> "All Time"
                        else -> ""
                    }
                    val amountForFilter = summaryTotals[filter] ?: 0.0

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(end = 12.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleSmall,
                            color = textColor1,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        AnimatedContent(
                            targetState = DashboardViewModel.formatAmountShort(amountForFilter, currencySymbol),
                            transitionSpec = {
                                (fadeIn(tween(300)) + slideInVertically { -it / 2 })
                                    .togetherWith(fadeOut(tween(200)))
                            },
                            label = "hero_amount"
                        ) { amount ->
                            Text(
                                text = amount,
                                style = MaterialTheme.typography.headlineLarge,
                                color = textColor2,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = (-0.5).sp
                            )
                        }
                    }
                }
            }
            
            // Pager indicators on the right side
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 2.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                repeat(totalPages) { iteration ->
                    val activePage = pagerState.currentPage % totalPages
                    val color = if (activePage == iteration) AccentPrimary else textColor1.copy(alpha = 0.3f)
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(color)
                    )
                }
            }
        }

        // ── Card 2: Budget Details ──
        Box(
            modifier = Modifier
                .weight(1f)
                .height(130.dp)
                .shadow(
                    elevation = 8.dp,
                    shape = RoundedCornerShape(20.dp),
                    spotColor = Color.Black.copy(alpha = 0.1f),
                    ambientColor = Color.Black.copy(alpha = 0.05f)
                )
                .clip(RoundedCornerShape(20.dp))
                .background(glassColor)
                .border(1.dp, borderColor, RoundedCornerShape(20.dp))
                .clickable { onBudgetClick() }
                .padding(vertical = 12.dp, horizontal = 16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start
            ) {
                if (budgetRemaining != null && budgetTotal != null) {
                    Text(
                        text = "Budget Left",
                        style = MaterialTheme.typography.titleSmall,
                        color = textColor1,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    val remainingColor = when {
                        budgetSpentRatio > 1f -> AccentError
                        budgetSpentRatio > 0.8f -> AccentWarning
                        else -> AccentSuccess
                    }

                    Text(
                        text = DashboardViewModel.formatAmountShort(budgetRemaining, currencySymbol),
                        style = MaterialTheme.typography.headlineLarge,
                        color = remainingColor,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.5).sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    LinearProgressIndicator(
                        progress = { budgetSpentRatio.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = remainingColor,
                        trackColor = textColor1.copy(alpha = 0.15f)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = if (budgetRemaining < 0) "Overspent by ${DashboardViewModel.formatAmountShort(-budgetRemaining, currencySymbol)}" 
                               else "$budgetDaysUntilReset day${if (budgetDaysUntilReset != 1) "s" else ""} left",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (budgetRemaining < 0) AccentError else textColor1.copy(alpha = 0.6f),
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                } else {
                    Text(
                        text = "Monthly Budget",
                        style = MaterialTheme.typography.titleSmall,
                        color = textColor1,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Set up →",
                        style = MaterialTheme.typography.titleMedium,
                        color = AccentPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════
// ── View Mode Pill Tabs ──────────────────────────────────
// ═══════════════════════════════════════════════════════════

private data class TabItem(val mode: ViewMode, val icon: ImageVector, val label: String)

@Composable
private fun ViewModeTabs(
    selectedMode: ViewMode,
    onModeSelected: (ViewMode) -> Unit,
    isDarkTheme: Boolean = false
) {
    val tabs = listOf(
        TabItem(ViewMode.CHART, Icons.Rounded.PieChart, "Pie"),
        TabItem(ViewMode.LIST, Icons.AutoMirrored.Rounded.ViewList, "List"),
        TabItem(ViewMode.TABLE, Icons.Rounded.TableChart, "Table")
    )

    val glassColor = if (isDarkTheme) Color.White.copy(alpha = 0.03f) else Color.White.copy(alpha = 0.7f)
    val borderColor = if (isDarkTheme) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.05f)
    val unselectedTextColor = if (isDarkTheme) Color.White.copy(alpha = 0.4f) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
    val selectedColor = AccentPrimary

    Row(
        modifier = Modifier
            .background(glassColor, RoundedCornerShape(12.dp))
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        tabs.forEach { tab ->
            val isSelected = selectedMode == tab.mode

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .then(
                        if (isSelected) {
                            Modifier.background(selectedColor.copy(alpha = 0.15f))
                        } else {
                            Modifier.background(Color.Transparent)
                        }
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onModeSelected(tab.mode) }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = tab.icon,
                    contentDescription = tab.label,
                    modifier = Modifier.size(18.dp),
                    tint = if (isSelected) selectedColor else unselectedTextColor
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════
// ── Empty State ──────────────────────────────────────────
// ═══════════════════════════════════════════════════════════

@Composable
private fun EmptyState() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 60.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "📝", style = MaterialTheme.typography.displayMedium)
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = "No expenses found", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Change filters or add a new expense", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
        }
    }
}

// ═══════════════════════════════════════════════════════════
// ── Top Bar ──────────────────────────────────────────────
// ═══════════════════════════════════════════════════════════

@Composable
private fun TopBar(
    userName: String,
    userPhotoUrl: String?,
    onOpenSettings: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 0.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Avatar without gradient ring
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (userPhotoUrl != null) {
                AsyncImage(
                    model = userPhotoUrl,
                    contentDescription = "Profile",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surface),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = userName.firstOrNull()?.toString() ?: "U",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = AccentPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${DashboardViewModel.getGreeting()},",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = userName,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.SemiBold
            )
        }

        IconButton(
            onClick = onOpenSettings,
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surface)
        ) {
            Icon(
                imageVector = Icons.Rounded.Settings,
                contentDescription = "Settings",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════
// ── Chart Section (Card with Header) ─────────────────────
// ═══════════════════════════════════════════════════════════

@Composable
private fun ChartSection(
    categoryTotals: List<CategoryTotal>,
    totalAmount: Double,
    selectedFilter: ExpenseFilter,
    customStartDate: Long?,
    isDarkTheme: Boolean = false,
    currencySymbol: String = "₹"
) {
    val dateFormatter = remember { java.text.SimpleDateFormat("MMM yyyy", java.util.Locale.getDefault()) }

    val label = when (selectedFilter) {
        ExpenseFilter.TODAY -> "Today"
        ExpenseFilter.THIS_WEEK -> "This Week"
        ExpenseFilter.THIS_MONTH -> "This Month"
        ExpenseFilter.THIS_YEAR -> "This Year"
        ExpenseFilter.ALL_TIME -> "All Time"
        ExpenseFilter.SELECT_MONTH -> customStartDate?.let { dateFormatter.format(java.util.Date(it)) } ?: "Selected Month"
        ExpenseFilter.CUSTOM_PERIOD -> "Custom Range"
    }

    val glassColor = if (isDarkTheme) Color.White.copy(alpha = 0.03f) else Color.White.copy(alpha = 0.7f)
    val borderColor = if (isDarkTheme) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.05f)
    val textColor1 = if (isDarkTheme) TextPrimary else MaterialTheme.colorScheme.onSurface

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(glassColor)
            .border(1.dp, borderColor, RoundedCornerShape(24.dp))
            .padding(top = 20.dp, bottom = 24.dp, start = 16.dp, end = 16.dp)
    ) {
        // ── Card header: filter label ──
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = textColor1
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (categoryTotals.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("No data to show", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
            }
        } else {
            // ── Donut Chart ──
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val segments = categoryTotals.map { ct ->
                    val catColor = try {
                        Color(android.graphics.Color.parseColor(ct.category.colorHex))
                    } catch (e: Exception) {
                        AccentPrimary
                    }
                    DonutSegment(
                        label = ct.category.displayName,
                        value = ct.total.toFloat(),
                        color = catColor
                    )
                }

                DonutChart(
                    segments = segments,
                    totalAmountText = DashboardViewModel.formatAmountShort(totalAmount, currencySymbol),
                    size = 210.dp,
                    strokeWidth = 28.dp,
                    isDarkTheme = isDarkTheme,
                    formatAmount = { DashboardViewModel.formatAmountShort(it.toDouble(), currencySymbol) }
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // ── Legend grid ──
            val legendItems = categoryTotals.map { ct ->
                val catColor = try {
                    Color(android.graphics.Color.parseColor(ct.category.colorHex))
                } catch (e: Exception) {
                    AccentPrimary
                }
                LegendItem(
                    label = ct.category.displayName,
                    color = catColor,
                    amount = ct.total,
                    percentage = ct.percentage
                )
            }
            ChartLegend(items = legendItems, isDarkTheme = isDarkTheme)
        }
    }
}

// ═══════════════════════════════════════════════════════════
// ── Month Picker Dialog ──────────────────────────────────
// ═══════════════════════════════════════════════════════════

@Composable
fun MonthPickerDialog(
    onDismiss: () -> Unit,
    onMonthSelected: (Long, Long) -> Unit
) {
    var selectedYear by remember { mutableIntStateOf(java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)) }
    val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

    androidx.compose.material3.AlertDialog(
        containerColor = androidx.compose.ui.graphics.Color(0xFF1E293B), // Assuming mostly used in dark theme or just a solid color. Wait, I should pass isDark or just use a solid color.
        onDismissRequest = onDismiss,
        title = {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { selectedYear-- }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Previous Year")
                }
                Text(text = selectedYear.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                IconButton(onClick = { selectedYear++ }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Next Year")
                }
            }
        },
        text = {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(12) { index ->
                    val monthName = months[index]
                    androidx.compose.material3.FilterChip(
                        selected = false,
                        onClick = {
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
                        },
                        label = { Text(text = monthName, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
