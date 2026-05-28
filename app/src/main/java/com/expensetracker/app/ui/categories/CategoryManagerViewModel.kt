package com.expensetracker.app.ui.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expensetracker.app.data.model.ExpenseCategory
import com.expensetracker.app.data.repository.AuthRepository
import com.expensetracker.app.data.repository.CategoryRepository
import com.expensetracker.app.data.repository.ExpenseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CategoryManagerUiState(
    val isLoading: Boolean = true,
    val categories: List<ExpenseCategory> = emptyList(),
    val errorMessage: String? = null
)

@HiltViewModel
class CategoryManagerViewModel @Inject constructor(
    private val categoryRepository: CategoryRepository,
    private val expenseRepository: ExpenseRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CategoryManagerUiState())
    val uiState: StateFlow<CategoryManagerUiState> = _uiState.asStateFlow()

    private val userId: String
        get() = authRepository.currentUser?.uid ?: ""

    init {
        loadCategories()
    }

    private fun loadCategories() {
        viewModelScope.launch {
            categoryRepository.getUserCategories(userId)
                .catch { e ->
                    _uiState.update { it.copy(errorMessage = e.localizedMessage ?: "Failed to load categories") }
                }
                .collect { categories ->
                    _uiState.update { it.copy(categories = categories, isLoading = false) }
                }
        }
    }

    fun addCategory(displayName: String, emoji: String, colorHex: String) {
        viewModelScope.launch {
            val category = ExpenseCategory(
                displayName = displayName.trim(),
                emoji = emoji,
                colorHex = colorHex
            )
            try {
                categoryRepository.createCategory(userId, category)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.localizedMessage ?: "Failed to create category") }
            }
        }
    }

    fun updateCategory(id: String, displayName: String, emoji: String, colorHex: String) {
        viewModelScope.launch {
            val category = ExpenseCategory(
                id = id,
                displayName = displayName.trim(),
                emoji = emoji,
                colorHex = colorHex
            )
            try {
                categoryRepository.createCategory(userId, category)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.localizedMessage ?: "Failed to update category") }
            }
        }
    }

    fun deleteCategory(categoryId: String) {
        viewModelScope.launch {
            try {
                val isUsed = expenseRepository.isCategoryUsed(userId, categoryId)
                if (isUsed) {
                    _uiState.update { it.copy(errorMessage = "Cannot delete: This category is currently being used by existing expenses.") }
                    return@launch
                }
                
                categoryRepository.deleteCategory(userId, categoryId)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.localizedMessage ?: "Failed to delete category") }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
