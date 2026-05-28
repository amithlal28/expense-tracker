package com.expensetracker.app.data.model

import androidx.compose.ui.graphics.Color
import com.expensetracker.app.ui.theme.CategoryEMI
import com.expensetracker.app.ui.theme.CategoryFood
import com.expensetracker.app.ui.theme.CategoryGames
import com.expensetracker.app.ui.theme.CategoryHome
import com.expensetracker.app.ui.theme.CategoryPersonal
import com.expensetracker.app.ui.theme.CategoryPetrol
import com.expensetracker.app.ui.theme.CategorySavings

data class ExpenseCategory(
    val id: String = "",
    val displayName: String = "",
    val colorHex: String = "#FFFFFF",
    val emoji: String = "💰"
) {
    // No-arg constructor for Firestore
    constructor() : this(id = "")

    fun toMap(): Map<String, Any?> = mapOf(
        "displayName" to displayName,
        "colorHex" to colorHex,
        "emoji" to emoji
    )

    companion object {
        fun fromMap(id: String, map: Map<String, Any?>): ExpenseCategory {
            return ExpenseCategory(
                id = id,
                displayName = map["displayName"] as? String ?: "",
                colorHex = map["colorHex"] as? String ?: "#FFFFFF",
                emoji = map["emoji"] as? String ?: "💰"
            )
        }

        // Default categories used when a user signs up
        val defaultCategories = listOf(
            ExpenseCategory("personal", "Personal", "#6C63FF", "👤"),
            ExpenseCategory("emi", "EMI", "#FF6B6B", "💳"),
            ExpenseCategory("savings", "Savings", "#4CAF50", "💰"),
            ExpenseCategory("food", "Food", "#FF9800", "🍕"),
            ExpenseCategory("home", "Home", "#00BCD4", "🏠"),
            ExpenseCategory("petrol", "Petrol", "#E91E63", "⛽"),
            ExpenseCategory("games", "Games", "#9C27B0", "🎮")
        )
    }
}

