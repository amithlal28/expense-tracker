package com.expensetracker.app.data.model

import java.util.UUID

/**
 * A single allocation bucket — one amount shared by multiple categories.
 * For example: ₹15,000 → [Food, Petrol] means their combined spending
 * is tracked against that single ₹15,000 limit.
 */
data class BudgetSplit(
    val id: String = "",
    val amount: Double = 0.0,
    val categoryIds: List<String> = emptyList()
) {
    // No-arg constructor for Firestore deserialization
    constructor() : this(id = "")

    fun toMap(): Map<String, Any?> = mapOf(
        "id" to id,
        "amount" to amount,
        "categoryIds" to categoryIds
    )

    companion object {
        fun fromMap(map: Map<String, Any?>): BudgetSplit {
            @Suppress("UNCHECKED_CAST")
            return BudgetSplit(
                id = map["id"] as? String ?: UUID.randomUUID().toString(),
                amount = (map["amount"] as? Number)?.toDouble() ?: 0.0,
                categoryIds = (map["categoryIds"] as? List<String>) ?: emptyList()
            )
        }
    }
}

/**
 * Monthly budget document stored at /users/{userId}/budgets/{monthYear}.
 * Document ID format: "MM-yyyy" (e.g., "05-2026").
 */
data class BudgetEntity(
    val monthYear: String = "",
    val totalBudget: Double = 0.0,
    val splits: List<BudgetSplit> = emptyList()
) {
    // No-arg constructor for Firestore deserialization
    constructor() : this(monthYear = "")

    fun toMap(): Map<String, Any?> = mapOf(
        "monthYear" to monthYear,
        "totalBudget" to totalBudget,
        "splits" to splits.map { it.toMap() }
    )

    companion object {
        fun fromMap(map: Map<String, Any?>): BudgetEntity {
            @Suppress("UNCHECKED_CAST")
            val rawSplits = map["splits"] as? List<Map<String, Any?>> ?: emptyList()
            return BudgetEntity(
                monthYear = map["monthYear"] as? String ?: "",
                totalBudget = (map["totalBudget"] as? Number)?.toDouble() ?: 0.0,
                splits = rawSplits.map { BudgetSplit.fromMap(it) }
            )
        }
    }
}
