package com.expensetracker.app.data.repository

import com.expensetracker.app.data.model.Expense
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

enum class ExpenseFilter {
    THIS_MONTH, THIS_WEEK, TODAY, THIS_YEAR, ALL_TIME, SELECT_MONTH, CUSTOM_PERIOD
}

@Singleton
class ExpenseRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private fun expensesCollection(userId: String) =
        firestore.collection("users").document(userId).collection("expenses")

    suspend fun addExpense(expense: Expense): Result<Unit> {
        return try {
            val docRef = expensesCollection(expense.userId).document()
            val expenseWithId = expense.copy(id = docRef.id)
            docRef.set(expenseWithId.toMap()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateExpense(expense: Expense): Result<Unit> {
        return try {
            expensesCollection(expense.userId)
                .document(expense.id)
                .set(expense.toMap())
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteExpense(userId: String, expenseId: String): Result<Unit> {
        return try {
            expensesCollection(userId).document(expenseId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun isCategoryUsed(userId: String, categoryId: String): Boolean {
        if (userId.isEmpty() || categoryId.isEmpty()) return false
        val snapshot = expensesCollection(userId)
            .whereEqualTo("categoryId", categoryId)
            .limit(1)
            .get()
            .await()
        return !snapshot.isEmpty
    }

    fun getExpenses(userId: String, filter: ExpenseFilter): Flow<List<Expense>> = callbackFlow {
        var query: Query = expensesCollection(userId)
            .orderBy("date", Query.Direction.DESCENDING)

        // Apply date filter
        val calendar = Calendar.getInstance()
        when (filter) {
            ExpenseFilter.THIS_WEEK -> {
                calendar.set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                val startOfWeek = Timestamp(calendar.time)
                query = query.whereGreaterThanOrEqualTo("date", startOfWeek)
            }
            ExpenseFilter.THIS_MONTH -> {
                calendar.set(Calendar.DAY_OF_MONTH, 1)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                val startOfMonth = Timestamp(calendar.time)
                query = query.whereGreaterThanOrEqualTo("date", startOfMonth)
            }
            ExpenseFilter.THIS_YEAR -> {
                calendar.set(Calendar.DAY_OF_YEAR, 1)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                val startOfYear = Timestamp(calendar.time)
                query = query.whereGreaterThanOrEqualTo("date", startOfYear)
            }
            ExpenseFilter.TODAY -> {
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                val startOfDay = Timestamp(calendar.time)
                query = query.whereGreaterThanOrEqualTo("date", startOfDay)
            }
            ExpenseFilter.ALL_TIME, ExpenseFilter.SELECT_MONTH, ExpenseFilter.CUSTOM_PERIOD -> {
                // No date filter for ALL_TIME. For CUSTOM periods, DashboardViewModel fetches ALL_TIME and filters locally.
            }
        }

        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val expenses = snapshot?.documents?.mapNotNull { doc ->
                doc.data?.let { data -> Expense.fromMap(doc.id, data) }
            } ?: emptyList()
            trySend(expenses)
        }

        awaitClose { listener.remove() }
    }
}
