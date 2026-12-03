package com.expensetracker.app.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expensetracker.app.data.model.Expense
import com.expensetracker.app.data.model.ExpenseCategory
import com.expensetracker.app.data.repository.AuthRepository
import com.expensetracker.app.data.repository.BudgetRepository
import com.expensetracker.app.data.repository.CategoryRepository
import com.expensetracker.app.data.repository.ExpenseFilter
import com.expensetracker.app.data.repository.ExpenseRepository
import com.google.firebase.Timestamp
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.ExperimentalCoroutinesApi
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject

enum class ViewMode { CHART, LIST, TABLE, SEARCH }

data class CategoryTotal(
    val category: ExpenseCategory,
    val total: Double,
    val percentage: Float
)

data class DashboardUiState(
    val isLoading: Boolean = true,
    val expenses: List<Expense> = emptyList(),
    val unfilteredExpenses: List<Expense> = emptyList(), // Store currently loaded time-filtered expenses before category filter
    val categoryTotals: List<CategoryTotal> = emptyList(),
    val categories: List<ExpenseCategory> = emptyList(),
    val totalAmount: Double = 0.0,
    val summaryTotals: Map<ExpenseFilter, Double> = emptyMap(),
    val selectedFilter: ExpenseFilter = ExpenseFilter.THIS_MONTH,
    val customStartDate: Long? = null,
    val customEndDate: Long? = null,
    val selectedCategoryFilters: Set<ExpenseCategory> = emptySet(),
    val searchQuery: String = "",
    val viewMode: ViewMode = ViewMode.CHART,
    val themePreference: com.expensetracker.app.data.repository.ThemePreference = com.expensetracker.app.data.repository.ThemePreference.SYSTEM,
    val userName: String = "",
    val userPhotoUrl: String? = null,
    val errorMessage: String? = null,
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val draftName: String = "",
    val draftAmount: String = "",
    val draftCategoryId: String? = null,
    val draftDate: Long? = null,
    val draftComment: String = "",
    val draftExpenseId: String? = null,
    val currencySymbol: String = "₹",
    // Budget card state
    val budgetRemaining: Double? = null,
    val budgetTotal: Double? = null,
    val budgetSpentRatio: Float = 0f,
    val budgetDaysUntilReset: Int = 0
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val categoryRepository: CategoryRepository,
    private val authRepository: AuthRepository,
    private val userPreferencesRepository: com.expensetracker.app.data.repository.UserPreferencesRepository,
    private val budgetRepository: BudgetRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private val userId: String
        get() = authRepository.currentUser?.uid ?: ""

    init {
        loadUserInfo()
        initializeData()
    }

    private fun loadUserInfo() {
        val user = authRepository.currentUser
        _uiState.update {
            it.copy(
                userName = user?.displayName?.split(" ")?.firstOrNull() ?: "User",
                userPhotoUrl = user?.photoUrl?.toString()
            )
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun initializeData() {
        viewModelScope.launch {
            // Run category initialization in parallel — don't block data loading
            launch {
                try {
                    categoryRepository.initializeDefaultCategoriesIfEmpty(userId)
                } catch (_: Exception) { /* non-critical */ }
            }

            launch {
                userPreferencesRepository.userPreferencesFlow
                    .map { it.themePreference }
                    .distinctUntilChanged()
                    .collect { theme ->
                        _uiState.update { it.copy(themePreference = theme) }
                    }
            }

            launch {
                userPreferencesRepository.userPreferencesFlow
                    .map { it.currencySymbol }
                    .distinctUntilChanged()
                    .collect { symbol ->
                        _uiState.update { it.copy(currencySymbol = symbol) }
                    }
            }

            val filterPrefsFlow = userPreferencesRepository.userPreferencesFlow
                .map { Triple(it.selectedFilter, it.customStartDate, it.customEndDate) }
                .distinctUntilChanged()

            val categoryFilterFlow = userPreferencesRepository.userPreferencesFlow
                .map { it.selectedCategoryIds }
                .distinctUntilChanged()

            val expensesFlow = expenseRepository.getExpenses(userId, com.expensetracker.app.data.repository.ExpenseFilter.ALL_TIME)
            val categoriesFlow = categoryRepository.getUserCategories(userId)
            val budgetFlow = budgetRepository.getOrCreateCurrentMonthBudget(userId)

            combine(
                filterPrefsFlow,
                categoryFilterFlow,
                categoriesFlow,
                expensesFlow,
                budgetFlow
            ) { filterPrefs, categoryIds, categories, allExpenses, budget ->
                val (timeFilter, customStart, customEnd) = filterPrefs
                
                val calendar = java.util.Calendar.getInstance()
                var startDate: com.google.firebase.Timestamp? = null
                var endDate: com.google.firebase.Timestamp? = null
                
                when (timeFilter) {
                    com.expensetracker.app.data.repository.ExpenseFilter.THIS_WEEK -> {
                        calendar.set(java.util.Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
                        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
                        calendar.set(java.util.Calendar.MINUTE, 0)
                        calendar.set(java.util.Calendar.SECOND, 0)
                        calendar.set(java.util.Calendar.MILLISECOND, 0)
                        startDate = com.google.firebase.Timestamp(calendar.time)
                    }
                    com.expensetracker.app.data.repository.ExpenseFilter.THIS_MONTH -> {
                        calendar.set(java.util.Calendar.DAY_OF_MONTH, 1)
                        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
                        calendar.set(java.util.Calendar.MINUTE, 0)
                        calendar.set(java.util.Calendar.SECOND, 0)
                        calendar.set(java.util.Calendar.MILLISECOND, 0)
                        startDate = com.google.firebase.Timestamp(calendar.time)
                    }
                    com.expensetracker.app.data.repository.ExpenseFilter.THIS_YEAR -> {
                        calendar.set(java.util.Calendar.DAY_OF_YEAR, 1)
                        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
                        calendar.set(java.util.Calendar.MINUTE, 0)
                        calendar.set(java.util.Calendar.SECOND, 0)
                        calendar.set(java.util.Calendar.MILLISECOND, 0)
                        startDate = com.google.firebase.Timestamp(calendar.time)
                    }
                    com.expensetracker.app.data.repository.ExpenseFilter.TODAY -> {
                        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
                        calendar.set(java.util.Calendar.MINUTE, 0)
                        calendar.set(java.util.Calendar.SECOND, 0)
                        calendar.set(java.util.Calendar.MILLISECOND, 0)
                        startDate = com.google.firebase.Timestamp(calendar.time)
                    }
                    com.expensetracker.app.data.repository.ExpenseFilter.ALL_TIME -> {
                        startDate = null
                    }
                    com.expensetracker.app.data.repository.ExpenseFilter.SELECT_MONTH,
                    com.expensetracker.app.data.repository.ExpenseFilter.CUSTOM_PERIOD -> {
                        startDate = customStart?.let { com.google.firebase.Timestamp(java.util.Date(it)) }
                        endDate = customEnd?.let { com.google.firebase.Timestamp(java.util.Date(it)) }
                    }
                }

                val timeFilteredExpenses = allExpenses.filter { 
                    val afterStart = startDate == null || it.date >= startDate
                    val beforeEnd = endDate == null || it.date <= endDate
                    afterStart && beforeEnd
                }

                val selectedCats = categories.filter { categoryIds.contains(it.id) }.toSet()

                val finalExpenses = if (selectedCats.isNotEmpty()) {
                    timeFilteredExpenses.filter { categoryIds.contains(it.categoryId) }
                } else {
                    timeFilteredExpenses
                }

                val totals = calculateCategoryTotals(finalExpenses, categories)
                val totalAmount = finalExpenses.sumOf { it.amount }

                // Pre-calculate summary totals for the pager independent of selected filter
                val summaryTotals = mutableMapOf<ExpenseFilter, Double>()
                val cal = java.util.Calendar.getInstance()
                
                // TODAY
                cal.timeInMillis = System.currentTimeMillis()
                cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
                cal.set(java.util.Calendar.MINUTE, 0)
                cal.set(java.util.Calendar.SECOND, 0)
                cal.set(java.util.Calendar.MILLISECOND, 0)
                val todayStart = com.google.firebase.Timestamp(cal.time)
                summaryTotals[ExpenseFilter.TODAY] = allExpenses.filter { it.date >= todayStart }.sumOf { it.amount }

                // THIS WEEK
                cal.timeInMillis = System.currentTimeMillis()
                cal.set(java.util.Calendar.DAY_OF_WEEK, cal.firstDayOfWeek)
                cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
                cal.set(java.util.Calendar.MINUTE, 0)
                cal.set(java.util.Calendar.SECOND, 0)
                cal.set(java.util.Calendar.MILLISECOND, 0)
                val weekStart = com.google.firebase.Timestamp(cal.time)
                summaryTotals[ExpenseFilter.THIS_WEEK] = allExpenses.filter { it.date >= weekStart }.sumOf { it.amount }

                // THIS MONTH
                cal.timeInMillis = System.currentTimeMillis()
                cal.set(java.util.Calendar.DAY_OF_MONTH, 1)
                cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
                cal.set(java.util.Calendar.MINUTE, 0)
                cal.set(java.util.Calendar.SECOND, 0)
                cal.set(java.util.Calendar.MILLISECOND, 0)
                val monthStart = com.google.firebase.Timestamp(cal.time)
                summaryTotals[ExpenseFilter.THIS_MONTH] = allExpenses.filter { it.date >= monthStart }.sumOf { it.amount }

                // THIS YEAR
                cal.timeInMillis = System.currentTimeMillis()
                cal.set(java.util.Calendar.DAY_OF_YEAR, 1)
                cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
                cal.set(java.util.Calendar.MINUTE, 0)
                cal.set(java.util.Calendar.SECOND, 0)
                cal.set(java.util.Calendar.MILLISECOND, 0)
                val yearStart = com.google.firebase.Timestamp(cal.time)
                summaryTotals[ExpenseFilter.THIS_YEAR] = allExpenses.filter { it.date >= yearStart }.sumOf { it.amount }

                // ALL TIME
                summaryTotals[ExpenseFilter.ALL_TIME] = allExpenses.sumOf { it.amount }

                // ── Budget card calculations ─────────────────────────────
                val budgetRemaining: Double?
                val budgetTotal: Double?
                val budgetSpentRatio: Float
                val budgetDaysUntilReset: Int

                if (budget != null && budget.totalBudget > 0) {
                    val monthlySpent = summaryTotals[ExpenseFilter.THIS_MONTH] ?: 0.0
                    budgetTotal = budget.totalBudget
                    budgetRemaining = budgetTotal - monthlySpent
                    budgetSpentRatio = (monthlySpent / budgetTotal).toFloat().coerceIn(0f, 1.5f)
                    val bCal = java.util.Calendar.getInstance()
                    val lastDayOfMonth = bCal.getActualMaximum(java.util.Calendar.DAY_OF_MONTH)
                    budgetDaysUntilReset = lastDayOfMonth - bCal.get(java.util.Calendar.DAY_OF_MONTH)
                } else {
                    budgetRemaining = null
                    budgetTotal = null
                    budgetSpentRatio = 0f
                    budgetDaysUntilReset = 0
                }

                _uiState.update {
                    it.copy(
                        categories = categories,
                        unfilteredExpenses = timeFilteredExpenses,
                        expenses = finalExpenses,
                        categoryTotals = totals,
                        totalAmount = totalAmount,
                        summaryTotals = summaryTotals,
                        selectedCategoryFilters = selectedCats,
                        selectedFilter = timeFilter,
                        customStartDate = customStart,
                        customEndDate = customEnd,
                        isLoading = false,
                        budgetRemaining = budgetRemaining,
                        budgetTotal = budgetTotal,
                        budgetSpentRatio = budgetSpentRatio,
                        budgetDaysUntilReset = budgetDaysUntilReset
                    )
                }
            }
            .catch { e ->
                _uiState.update { it.copy(errorMessage = e.localizedMessage ?: "Failed to load data", isLoading = false) }
            }
            .collect {
                // state is already updated in combine, we just need to consume the flow
            }
        }
    }

    fun setViewMode(mode: ViewMode) {
        _uiState.update { it.copy(viewMode = mode) }
    }

    fun toggleTheme() {
        viewModelScope.launch {
            val currentPref = _uiState.value.themePreference
            val newPref = if (currentPref == com.expensetracker.app.data.repository.ThemePreference.DARK) {
                com.expensetracker.app.data.repository.ThemePreference.LIGHT
            } else {
                com.expensetracker.app.data.repository.ThemePreference.DARK
            }
            userPreferencesRepository.setThemePreference(newPref)
            _uiState.update { it.copy(themePreference = newPref) }
        }
    }

    /** Light / Dark / System (Settings → Appearance). Delegates to the existing preference store. */
    fun setThemePreference(pref: com.expensetracker.app.data.repository.ThemePreference) {
        viewModelScope.launch {
            userPreferencesRepository.setThemePreference(pref)
            _uiState.update { it.copy(themePreference = pref) }
        }
    }

    fun loadFilteredExpenses(filter: ExpenseFilter) {
        viewModelScope.launch {
            userPreferencesRepository.setSelectedFilter(filter)
            // If they click a pre-set filter, clear custom dates to avoid confusion
            if (filter != com.expensetracker.app.data.repository.ExpenseFilter.SELECT_MONTH && filter != com.expensetracker.app.data.repository.ExpenseFilter.CUSTOM_PERIOD) {
                userPreferencesRepository.setCustomDateRange(null, null)
            }
            _uiState.update { it.copy(selectedFilter = filter) }
        }
    }

    fun setCustomDateRange(startDate: Long, endDate: Long, isMonthSelection: Boolean = false) {
        viewModelScope.launch {
            val filter = if (isMonthSelection) com.expensetracker.app.data.repository.ExpenseFilter.SELECT_MONTH else com.expensetracker.app.data.repository.ExpenseFilter.CUSTOM_PERIOD
            userPreferencesRepository.setCustomDateRange(startDate, endDate)
            userPreferencesRepository.setSelectedFilter(filter)
            _uiState.update { it.copy(selectedFilter = filter, customStartDate = startDate, customEndDate = endDate) }
        }
    }

    fun filterByCategory(category: ExpenseCategory?) {
        viewModelScope.launch {
            if (category == null) {
                _uiState.update { state ->
                    state.copy(
                        expenses = state.unfilteredExpenses,
                        selectedCategoryFilters = emptySet(),
                        categoryTotals = calculateCategoryTotals(state.unfilteredExpenses, state.categories),
                        totalAmount = state.unfilteredExpenses.sumOf { it.amount }
                    )
                }
                userPreferencesRepository.clearCategoryFilter()
            } else {
                _uiState.update { state ->
                    val newFilters = if (state.selectedCategoryFilters.contains(category)) {
                        state.selectedCategoryFilters - category
                    } else {
                        state.selectedCategoryFilters + category
                    }
                    val filtered = if (newFilters.isNotEmpty()) {
                        state.unfilteredExpenses.filter { exp -> newFilters.any { it.id == exp.categoryId } }
                    } else {
                        state.unfilteredExpenses
                    }
                    state.copy(
                        expenses = filtered,
                        selectedCategoryFilters = newFilters,
                        categoryTotals = calculateCategoryTotals(filtered, state.categories),
                        totalAmount = filtered.sumOf { it.amount }
                    )
                }
                userPreferencesRepository.toggleCategoryId(category.id)
            }
        }
    }

    fun addExpense(
        name: String,
        amount: Double,
        category: ExpenseCategory,
        date: Date,
        comment: String
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }

            val expense = Expense(
                userId = userId,
                expenseName = name,
                amount = amount,
                categoryId = category.id,
                date = Timestamp(date),
                comment = comment
            )

            expenseRepository.addExpense(expense)
                .onSuccess {
                    _uiState.update { it.copy(
                        isSaving = false, saveSuccess = true,
                        draftName = "", draftAmount = "", draftCategoryId = null, draftDate = null, draftComment = "", draftExpenseId = null
                    ) }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            errorMessage = e.localizedMessage ?: "Failed to save expense"
                        )
                    }
                }
        }
    }

    fun updateExpense(
        id: String,
        name: String,
        amount: Double,
        category: ExpenseCategory,
        date: Date,
        comment: String
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }

            val expense = Expense(
                id = id,
                userId = userId,
                expenseName = name,
                amount = amount,
                categoryId = category.id,
                date = Timestamp(date),
                comment = comment
            )

            expenseRepository.updateExpense(expense)
                .onSuccess {
                    _uiState.update { it.copy(
                        isSaving = false, saveSuccess = true,
                        draftName = "", draftAmount = "", draftCategoryId = null, draftDate = null, draftComment = "", draftExpenseId = null
                    ) }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            errorMessage = e.localizedMessage ?: "Failed to update expense"
                        )
                    }
                }
        }
    }

    fun deleteExpense(expenseId: String) {
        viewModelScope.launch {
            expenseRepository.deleteExpense(userId, expenseId)
                .onFailure { e ->
                    _uiState.update {
                        it.copy(errorMessage = e.localizedMessage ?: "Failed to delete expense")
                    }
                }
        }
    }

    fun clearSaveSuccess() {
        _uiState.update { it.copy(saveSuccess = false) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun updateDraftExpense(name: String, amount: String, categoryId: String?, date: Long, comment: String, expenseId: String? = null) {
        _uiState.update { it.copy(
            draftName = name,
            draftAmount = amount,
            draftCategoryId = categoryId,
            draftDate = date,
            draftComment = comment,
            draftExpenseId = expenseId
        ) }
    }

    fun signOut() {
        authRepository.signOut()
    }

    fun setCurrencySymbol(symbol: String) {
        viewModelScope.launch {
            userPreferencesRepository.setCurrencySymbol(symbol)
        }
    }

    private fun calculateCategoryTotals(expenses: List<Expense>, categories: List<ExpenseCategory>): List<CategoryTotal> {
        val totalAmount = expenses.sumOf { it.amount }
        if (totalAmount == 0.0) return emptyList()

        return expenses
            .groupBy { it.categoryId }
            .map { (catId, categoryExpenses) ->
                val categoryTotal = categoryExpenses.sumOf { it.amount }
                val category = categories.find { it.id == catId } ?: ExpenseCategory(id = catId, displayName = "Unknown")
                CategoryTotal(
                    category = category,
                    total = categoryTotal,
                    percentage = (categoryTotal / totalAmount * 100).toFloat()
                )
            }
            .sortedByDescending { it.total }
    }

    companion object {
        fun formatAmountShort(amount: Double, symbol: String = "₹"): String {
            return when {
                amount >= 10_00_000 -> "$symbol${String.format("%.1f", amount / 10_00_000)}M"
                amount >= 1_000 -> "$symbol${String.format("%.1f", amount / 1_000)}K"
                else -> "$symbol${String.format("%.0f", amount)}"
            }
        }

        fun formatAmount(amount: Double, symbol: String = "₹"): String {
            val format = java.text.DecimalFormat("#,##,##0")
            return "$symbol${format.format(amount)}"
        }

        fun formatDate(timestamp: Timestamp): String {
            val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            return sdf.format(timestamp.toDate())
        }

        fun getGreeting(): String {
            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            return when {
                hour < 12 -> "Good morning"
                hour < 17 -> "Good afternoon"
                else -> "Good evening"
            }
        }
    }
}
