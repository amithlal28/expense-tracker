package com.expensetracker.app.data.repository

import com.expensetracker.app.data.model.BudgetEntity
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BudgetRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private fun budgetsCollection(userId: String) =
        firestore.collection("users").document(userId).collection("budgets")

    private fun getCurrentMonthYear(): String {
        val sdf = SimpleDateFormat("MM-yyyy", Locale.US)
        return sdf.format(Calendar.getInstance().time)
    }

    /**
     * Real-time listener on the current month's budget document.
     * Implements auto-reset: if the current month document doesn't exist,
     * copies the most recent past month's budget as the new month's template.
     * Emits null if no budget has ever been set up.
     */
    fun getOrCreateCurrentMonthBudget(userId: String): Flow<BudgetEntity?> = callbackFlow {
        if (userId.isEmpty()) {
            trySend(null)
            close()
            return@callbackFlow
        }

        val currentMonthYear = getCurrentMonthYear()
        val docRef = budgetsCollection(userId).document(currentMonthYear)

        val listener = docRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }

            if (snapshot != null && snapshot.exists()) {
                val budget = snapshot.data?.let { BudgetEntity.fromMap(it) }
                trySend(budget)
            } else {
                // Document doesn't exist — attempt auto-reset from most recent past month
                // Launch a one-time copy in a fire-and-forget manner; the snapshot listener
                // will pick up the newly created document automatically.
                trySend(null)
                CoroutineScope(Dispatchers.IO).launch {
                    autoResetFromPreviousMonth(userId, currentMonthYear)
                }
            }
        }

        awaitClose { listener.remove() }
    }

    /**
     * Copies the most recent past month's budget into the current month document.
     * If no past budget exists, does nothing (user hasn't set up a budget yet).
     */
    private suspend fun autoResetFromPreviousMonth(userId: String, currentMonthYear: String) {
        try {
            // Check if current document already exists (race condition guard)
            val currentDoc = budgetsCollection(userId).document(currentMonthYear).get().await()
            if (currentDoc.exists()) return

            // Find the most recent past budget document
            val pastBudgets = budgetsCollection(userId)
                .orderBy("monthYear", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .limit(1)
                .get()
                .await()

            if (pastBudgets.isEmpty) return // No budget ever set up

            val pastData = pastBudgets.documents.first().data ?: return
            val pastBudget = BudgetEntity.fromMap(pastData)

            // Create new month's budget from the past template
            val newBudget = pastBudget.copy(monthYear = currentMonthYear)
            budgetsCollection(userId)
                .document(currentMonthYear)
                .set(newBudget.toMap())
                .await()
        } catch (_: Exception) {
            // Non-critical: if auto-reset fails, user can still manually set up
        }
    }

    suspend fun saveBudget(userId: String, budget: BudgetEntity): Result<Unit> {
        return try {
            budgetsCollection(userId)
                .document(budget.monthYear)
                .set(budget.toMap())
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
