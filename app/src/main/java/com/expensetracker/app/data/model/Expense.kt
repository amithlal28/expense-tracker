package com.expensetracker.app.data.model

import com.google.firebase.Timestamp

data class Expense(
    val id: String = "",
    val userId: String = "",
    val expenseName: String = "",
    val amount: Double = 0.0,
    val categoryId: String = "",
    val date: Timestamp = Timestamp.now(),
    val comment: String = ""
) {
    // No-arg constructor for Firestore deserialization
    constructor() : this(id = "")

    fun toMap(): Map<String, Any?> = mapOf(
        "userId" to userId,
        "expenseName" to expenseName,
        "amount" to amount,
        "categoryId" to categoryId,
        "date" to date,
        "comment" to comment
    )

    companion object {
        fun fromMap(id: String, map: Map<String, Any?>): Expense {
            return Expense(
                id = id,
                userId = map["userId"] as? String ?: "",
                expenseName = map["expenseName"] as? String ?: "",
                amount = (map["amount"] as? Number)?.toDouble() ?: 0.0,
                categoryId = map["categoryId"] as? String ?: map["category"] as? String ?: "", // fallback for old data
                date = map["date"] as? Timestamp ?: Timestamp.now(),
                comment = map["comment"] as? String ?: ""
            )
        }
    }
}
