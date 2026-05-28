package com.expensetracker.app.data.repository

import com.expensetracker.app.data.model.ExpenseCategory
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategoryRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    fun getUserCategories(userId: String): Flow<List<ExpenseCategory>> = callbackFlow {
        if (userId.isEmpty()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        val collection = firestore.collection("users").document(userId).collection("categories")
        
        val subscription = collection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            
            if (snapshot != null) {
                val categories = snapshot.documents.map { doc ->
                    ExpenseCategory.fromMap(doc.id, doc.data ?: emptyMap())
                }.sortedBy { it.displayName }
                trySend(categories)
            }
        }

        awaitClose { subscription.remove() }
    }

    suspend fun createCategory(userId: String, category: ExpenseCategory) {
        if (userId.isEmpty()) return
        val collection = firestore.collection("users").document(userId).collection("categories")
        
        if (category.id.isEmpty()) {
            val docRef = collection.document()
            docRef.set(category.toMap()).await()
        } else {
            collection.document(category.id).set(category.toMap()).await()
        }
    }

    suspend fun deleteCategory(userId: String, categoryId: String) {
        if (userId.isEmpty() || categoryId.isEmpty()) return
        firestore.collection("users").document(userId).collection("categories").document(categoryId).delete().await()
    }
    
    suspend fun initializeDefaultCategoriesIfEmpty(userId: String) {
        if (userId.isEmpty()) return
        val collection = firestore.collection("users").document(userId).collection("categories")
        val existing = collection.limit(1).get().await()
        
        if (existing.isEmpty) {
            val batch = firestore.batch()
            ExpenseCategory.defaultCategories.forEach { category ->
                val docRef = collection.document(category.id)
                batch.set(docRef, category.toMap())
            }
            batch.commit().await()
        }
    }
}
