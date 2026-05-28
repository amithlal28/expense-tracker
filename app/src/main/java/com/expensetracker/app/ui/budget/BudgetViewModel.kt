package com.expensetracker.app.ui.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expensetracker.app.data.model.BudgetEntity
import com.expensetracker.app.data.model.BudgetSplit
import com.expensetracker.app.data.model.ExpenseCategory
import com.expensetracker.app.data.repository.AuthRepository
import com.expensetracker.app.data.repository.BudgetRepository
import com.expensetracker.app.data.repository.CategoryRepository
import com.expensetracker.app.data.repository.ExpenseFilter
import com.expensetracker.app.data.repository.ExpenseRepository
import com.expensetracker.app.data.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID
import javax.inject.Inject

/**
 * Represents a single editable split in the setup UI.
 */
data class DraftSplit(
    val id: String = UUID.randomUUID().toString(),
    val amount: String = "",
    val selectedCategoryIds: Set<String> = emptySet()
)

/**
 * Computed info for each split, displayed on the budget detail / dashboard.
 */
data class SplitBudgetInfo(
    val split: BudgetSplit,
    val categories: List<ExpenseCategory>,
    val expenses: List<com.expensetracker.app.data.model.Expense>,
    val spent: Double,
    val remaining: Double,
    val isOverBudget: Boolean
)

data class BudgetUiState(
    val isLoading: Boolean = true,
    val budget: BudgetEntity? = null,
    val totalSpent: Double = 0.0,
    val totalRemaining: Double = 0.0,
    val spentRatio: Float = 0f,
    val splitBreakdown: List<SplitBudgetInfo> = emptyList(),
    val daysUntilReset: Int = 0,
    val currencySymbol: String = "₹",
    val categories: List<ExpenseCategory> = emptyList(),
    // Setup fields
    val draftTotalBudget: String = "",
    val draftSplits: List<DraftSplit> = emptyList(),
    val allocationError: String? = null,
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class BudgetViewModel @Inject constructor(
    private val budgetRepository: BudgetRepository,
    private val expenseRepository: ExpenseRepository,
    private val categoryRepository: CategoryRepository,
    private val authRepository: AuthRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BudgetUiState())
    val uiState: StateFlow<BudgetUiState> = _uiState.asStateFlow()

    private val userId: String
        get() = authRepository.currentUser?.uid ?: ""

    init {
        loadBudgetData()
    }

    private fun loadBudgetData() {
        viewModelScope.launch {
            // Observe currency preference
            launch {
                userPreferencesRepository.userPreferencesFlow
                    .map { it.currencySymbol }
                    .distinctUntilChanged()
                    .collect { symbol ->
                        _uiState.update { it.copy(currencySymbol = symbol) }
                    }
            }

            val budgetFlow = budgetRepository.getOrCreateCurrentMonthBudget(userId)
            val expensesFlow = expenseRepository.getExpenses(userId, ExpenseFilter.THIS_MONTH)
            val categoriesFlow = categoryRepository.getUserCategories(userId)

            combine(budgetFlow, expensesFlow, categoriesFlow) { budget, expenses, categories ->
                val totalSpent = expenses.sumOf { it.amount }
                val totalBudget = budget?.totalBudget ?: 0.0
                val totalRemaining = totalBudget - totalSpent
                val spentRatio = if (totalBudget > 0) (totalSpent / totalBudget).toFloat().coerceIn(0f, 1.5f) else 0f

                // Calculate per-split breakdown
                val splitBreakdown = budget?.splits?.map { split ->
                    val splitCategories = categories.filter { it.id in split.categoryIds }
                    val splitExpenses = expenses.filter { it.categoryId in split.categoryIds }
                    val splitSpent = splitExpenses.sumOf { it.amount }
                    SplitBudgetInfo(
                        split = split,
                        categories = splitCategories,
                        expenses = splitExpenses,
                        spent = splitSpent,
                        remaining = split.amount - splitSpent,
                        isOverBudget = splitSpent > split.amount
                    )
                } ?: emptyList()

                // Calculate days until end of current month
                val cal = Calendar.getInstance()
                val lastDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
                val currentDay = cal.get(Calendar.DAY_OF_MONTH)
                val daysUntilReset = lastDay - currentDay

                // Populate draft fields from existing budget (for editing)
                val draftTotal = if (_uiState.value.draftTotalBudget.isEmpty() && budget != null) {
                    budget.totalBudget.toLong().toString()
                } else {
                    _uiState.value.draftTotalBudget
                }

                val draftSplits = if (_uiState.value.draftSplits.isEmpty() && budget != null && budget.splits.isNotEmpty()) {
                    budget.splits.map { split ->
                        DraftSplit(
                            id = split.id,
                            amount = split.amount.toLong().toString(),
                            selectedCategoryIds = split.categoryIds.toSet()
                        )
                    }
                } else if (_uiState.value.draftSplits.isEmpty()) {
                    // Default: start with one empty split
                    listOf(DraftSplit())
                } else {
                    _uiState.value.draftSplits
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        budget = budget,
                        totalSpent = totalSpent,
                        totalRemaining = totalRemaining,
                        spentRatio = spentRatio,
                        splitBreakdown = splitBreakdown,
                        daysUntilReset = daysUntilReset,
                        categories = categories,
                        draftTotalBudget = draftTotal,
                        draftSplits = draftSplits
                    )
                }
            }
                .catch { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = e.localizedMessage ?: "Failed to load budget data"
                        )
                    }
                }
                .collect { /* state updated in combine */ }
        }
    }

    // ── Setup Actions ──────────────────────────────────────

    fun updateDraftTotalBudget(value: String) {
        if (value.isEmpty() || value.matches(Regex("^\\d*\\.?\\d*$"))) {
            _uiState.update { it.copy(draftTotalBudget = value, allocationError = null) }
        }
    }

    fun addSplit() {
        _uiState.update { it.copy(draftSplits = it.draftSplits + DraftSplit()) }
    }

    fun removeSplit(splitId: String) {
        _uiState.update { state ->
            state.copy(draftSplits = state.draftSplits.filter { it.id != splitId }, allocationError = null)
        }
    }

    fun updateSplitAmount(splitId: String, value: String) {
        if (value.isNotEmpty() && !value.matches(Regex("^\\d*\\.?\\d*$"))) return
        _uiState.update { state ->
            state.copy(
                draftSplits = state.draftSplits.map {
                    if (it.id == splitId) it.copy(amount = value) else it
                },
                allocationError = null
            )
        }
    }

    fun toggleCategoryInSplit(splitId: String, categoryId: String) {
        _uiState.update { state ->
            state.copy(
                draftSplits = state.draftSplits.map { split ->
                    if (split.id == splitId) {
                        val newIds = if (categoryId in split.selectedCategoryIds) {
                            split.selectedCategoryIds - categoryId
                        } else {
                            split.selectedCategoryIds + categoryId
                        }
                        split.copy(selectedCategoryIds = newIds)
                    } else {
                        split
                    }
                },
                allocationError = null
            )
        }
    }

    /**
     * Returns the set of all category IDs that are already assigned to any split
     * other than the specified one.
     */
    fun getAssignedCategoryIds(excludeSplitId: String): Set<String> {
        return _uiState.value.draftSplits
            .filter { it.id != excludeSplitId }
            .flatMap { it.selectedCategoryIds }
            .toSet()
    }

    fun getUnallocatedAmount(): Double {
        val total = _uiState.value.draftTotalBudget.toDoubleOrNull() ?: 0.0
        val allocated = _uiState.value.draftSplits.sumOf { it.amount.toDoubleOrNull() ?: 0.0 }
        return total - allocated
    }

    fun hasUnsavedChanges(): Boolean {
        val state = _uiState.value
        val budget = state.budget

        val currentDraftTotal = state.draftTotalBudget
        val currentDraftSplits = state.draftSplits

        val originalTotal = budget?.totalBudget?.toLong()?.toString() ?: ""
        val originalSplits = budget?.splits?.map { split ->
            DraftSplit(
                id = split.id,
                amount = split.amount.toLong().toString(),
                selectedCategoryIds = split.categoryIds.toSet()
            )
        } ?: listOf(DraftSplit()) // Default if no budget

        // Compare total budget string
        if (currentDraftTotal != originalTotal) return true

        // Compare splits size
        if (currentDraftSplits.size != originalSplits.size) return true

        // Compare splits content
        for (i in currentDraftSplits.indices) {
            val draft = currentDraftSplits[i]
            val orig = originalSplits[i]
            if (draft.amount != orig.amount || draft.selectedCategoryIds != orig.selectedCategoryIds) {
                return true
            }
        }

        return false
    }

    fun saveBudget() {
        val state = _uiState.value
        val totalBudget = state.draftTotalBudget.toDoubleOrNull()

        if (totalBudget == null || totalBudget <= 0) {
            _uiState.update { it.copy(allocationError = "Enter a valid total budget") }
            return
        }

        val validSplits = state.draftSplits.filter { it.amount.isNotEmpty() || it.selectedCategoryIds.isNotEmpty() }

        // Validate splits
        for (split in validSplits) {
            val splitAmount = split.amount.toDoubleOrNull()
            if (splitAmount == null || splitAmount <= 0) {
                _uiState.update { it.copy(allocationError = "Each split must have a positive amount") }
                return
            }
            if (split.selectedCategoryIds.isEmpty()) {
                _uiState.update { it.copy(allocationError = "Each split must have at least one category") }
                return
            }
        }

        val totalAllocated = validSplits.sumOf { it.amount.toDoubleOrNull() ?: 0.0 }
        if (totalAllocated > totalBudget) {
            _uiState.update { it.copy(allocationError = "Allocations exceed total budget") }
            return
        }

        val currentMonthYear = SimpleDateFormat("MM-yyyy", Locale.US).format(Calendar.getInstance().time)
        val budgetEntity = BudgetEntity(
            monthYear = currentMonthYear,
            totalBudget = totalBudget,
            splits = validSplits.map { draft ->
                BudgetSplit(
                    id = draft.id,
                    amount = draft.amount.toDoubleOrNull() ?: 0.0,
                    categoryIds = draft.selectedCategoryIds.toList()
                )
            }
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            budgetRepository.saveBudget(userId, budgetEntity)
                .onSuccess {
                    _uiState.update { it.copy(isSaving = false, saveSuccess = true) }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            errorMessage = e.localizedMessage ?: "Failed to save budget"
                        )
                    }
                }
        }
    }

    fun clearSaveSuccess() {
        _uiState.update { it.copy(saveSuccess = false) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null, allocationError = null) }
    }
}
