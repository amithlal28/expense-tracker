package com.expensetracker.app.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

enum class ThemePreference {
    SYSTEM, LIGHT, DARK
}

data class UserPreferences(
    val themePreference: ThemePreference,
    val selectedFilter: ExpenseFilter,
    val selectedCategoryIds: Set<String>,
    val customStartDate: Long? = null,
    val customEndDate: Long? = null,
    val currencySymbol: String = "₹"
)

@Singleton
class UserPreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dataStore = context.dataStore

    private object Keys {
        val THEME_PREF = stringPreferencesKey("theme_pref")
        val SELECTED_FILTER = stringPreferencesKey("selected_filter")
        val SELECTED_CATEGORY_IDS = stringSetPreferencesKey("selected_category_ids")
        val CUSTOM_START_DATE = longPreferencesKey("custom_start_date")
        val CUSTOM_END_DATE = longPreferencesKey("custom_end_date")
        val CURRENCY_SYMBOL = stringPreferencesKey("currency_symbol")
    }

    val userPreferencesFlow: Flow<UserPreferences> = dataStore.data.map { preferences ->
        val themeString = preferences[Keys.THEME_PREF] ?: ThemePreference.SYSTEM.name
        val themePref = try { ThemePreference.valueOf(themeString) } catch (e: Exception) { ThemePreference.SYSTEM }
        
        val filterString = preferences[Keys.SELECTED_FILTER] ?: ExpenseFilter.THIS_MONTH.name
        val selectedFilter = try { ExpenseFilter.valueOf(filterString) } catch (e: Exception) { ExpenseFilter.THIS_MONTH }
        
        val categoryIds = preferences[Keys.SELECTED_CATEGORY_IDS] ?: emptySet()
        
        val customStartDate = preferences[Keys.CUSTOM_START_DATE]
        val customEndDate = preferences[Keys.CUSTOM_END_DATE]
        val currencySymbol = preferences[Keys.CURRENCY_SYMBOL] ?: "₹"
        
        UserPreferences(themePref, selectedFilter, categoryIds, customStartDate, customEndDate, currencySymbol)
    }

    suspend fun setThemePreference(themePreference: ThemePreference) {
        dataStore.edit { preferences ->
            preferences[Keys.THEME_PREF] = themePreference.name
        }
    }

    suspend fun setSelectedFilter(filter: ExpenseFilter) {
        dataStore.edit { preferences ->
            preferences[Keys.SELECTED_FILTER] = filter.name
        }
    }

    suspend fun toggleCategoryId(categoryId: String) {
        dataStore.edit { preferences ->
            val current = preferences[Keys.SELECTED_CATEGORY_IDS] ?: emptySet()
            if (current.contains(categoryId)) {
                preferences[Keys.SELECTED_CATEGORY_IDS] = current - categoryId
            } else {
                preferences[Keys.SELECTED_CATEGORY_IDS] = current + categoryId
            }
        }
    }

    suspend fun clearCategoryFilter() {
        dataStore.edit { preferences ->
            preferences.remove(Keys.SELECTED_CATEGORY_IDS)
        }
    }

    suspend fun setCustomDateRange(startDate: Long?, endDate: Long?) {
        dataStore.edit { preferences ->
            if (startDate != null) preferences[Keys.CUSTOM_START_DATE] = startDate else preferences.remove(Keys.CUSTOM_START_DATE)
            if (endDate != null) preferences[Keys.CUSTOM_END_DATE] = endDate else preferences.remove(Keys.CUSTOM_END_DATE)
        }
    }

    suspend fun setCurrencySymbol(symbol: String) {
        dataStore.edit { preferences ->
            preferences[Keys.CURRENCY_SYMBOL] = symbol
        }
    }
}
