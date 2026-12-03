package com.expensetracker.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.expensetracker.app.MainActivity
import com.expensetracker.app.data.repository.dataStore
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.Source
import com.google.android.gms.tasks.Task
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import java.text.NumberFormat
import java.util.Calendar

/** One category's share of this month's spending, as shown on the widgets. */
data class WidgetCategory(
    val id: String,
    val name: String,
    val emoji: String,
    val color: Int,
    val total: Double,
)

data class WidgetSnapshot(
    val signedIn: Boolean,
    val currency: String,
    val total: Double,
    val count: Int,
    /** Spent categories, largest first. */
    val spent: List<WidgetCategory>,
    /** Shortcuts for quick add: most-spent categories first, then the rest in list order. */
    val shortcuts: List<WidgetCategory>,
) {
    fun money(value: Double): String = currency + NumberFormat.getIntegerInstance().format(Math.round(value))
}

/** Reads this month's totals for the widgets (Firestore local cache first, so it is instant/offline). */
object WidgetData {

    suspend fun load(context: Context): WidgetSnapshot {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
            ?: return WidgetSnapshot(false, "₹", 0.0, 0, emptyList(), emptyList())

        val currency = try {
            val key = androidx.datastore.preferences.core.stringPreferencesKey("currency_symbol")
            context.dataStore.data.first()[key] ?: "₹"
        } catch (_: Exception) { "₹" }

        val user = FirebaseFirestore.getInstance().collection("users").document(uid)
        val categoryDocs = fetch { user.collection("categories").get(it) }?.documents.orEmpty()

        val start = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1); set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        val expenseDocs = fetch {
            user.collection("expenses").whereGreaterThanOrEqualTo("date", Timestamp(start.time)).get(it)
        }?.documents.orEmpty()

        val totals = mutableMapOf<String, Double>()
        var total = 0.0
        expenseDocs.forEach { d ->
            val amount = d.getDouble("amount") ?: 0.0
            total += amount
            val cat = d.getString("categoryId") ?: ""
            totals[cat] = (totals[cat] ?: 0.0) + amount
        }

        val categories = categoryDocs.map { it.toWidgetCategory(totals[it.id] ?: 0.0) }
        val spent = categories.filter { it.total > 0 }.sortedByDescending { it.total }
        val shortcuts = spent + categories.filter { it.total <= 0 }
        return WidgetSnapshot(true, currency, total, expenseDocs.size, spent, shortcuts)
    }

    /** Cache first (fast, works offline); falls back to the server if the cache is empty. */
    private suspend fun fetch(query: (Source) -> Task<QuerySnapshot>): QuerySnapshot? {
        val cached = try { query(Source.CACHE).await() } catch (_: Exception) { null }
        if (cached != null && !cached.isEmpty) return cached
        return try { query(Source.DEFAULT).await() } catch (_: Exception) { cached }
    }

    private fun DocumentSnapshot.toWidgetCategory(total: Double) = WidgetCategory(
        id = id,
        name = getString("displayName") ?: "",
        emoji = getString("emoji") ?: "💰",
        color = try { android.graphics.Color.parseColor(getString("colorHex") ?: "#A8A29E") } catch (_: Exception) { 0xFFA8A29E.toInt() },
        total = total,
    )
}

/** Intents / refresh helpers shared by the widgets, the launcher shortcut and MainActivity. */
object WidgetActions {
    const val ACTION_ADD_EXPENSE = "com.expensetracker.app.action.ADD_EXPENSE"
    const val EXTRA_CATEGORY_ID = "category_id"

    fun openApp(context: Context, requestCode: Int = 0): PendingIntent = PendingIntent.getActivity(
        context, requestCode,
        Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    )

    fun addExpense(context: Context, categoryId: String?, requestCode: Int): PendingIntent = PendingIntent.getActivity(
        context, requestCode,
        Intent(context, MainActivity::class.java)
            .setAction(ACTION_ADD_EXPENSE)
            .putExtra(EXTRA_CATEGORY_ID, categoryId)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    )

    /** Redraws every placed widget (called when the app goes to the background). */
    fun refreshAll(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        listOf(ExpenseWidgetProvider::class.java, QuickAddWidgetProvider::class.java).forEach { cls ->
            val ids = manager.getAppWidgetIds(ComponentName(context, cls))
            if (ids.isNotEmpty()) {
                context.sendBroadcast(
                    Intent(context, cls)
                        .setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
                        .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                )
            }
        }
    }

    fun isNight(context: Context): Boolean =
        (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
}

/**
 * A pending "add expense" request from a widget or the launcher shortcut. Navigation brings the
 * user to Home, and Home opens the add sheet (category preselected) and clears it.
 */
object QuickLaunch {
    data class AddExpense(val categoryId: String?)

    var pending by mutableStateOf<AddExpense?>(null)

    fun handle(intent: Intent?) {
        if (intent?.action == WidgetActions.ACTION_ADD_EXPENSE) {
            pending = AddExpense(intent.getStringExtra(WidgetActions.EXTRA_CATEGORY_ID))
            intent.action = null // don't replay on rotation
        }
    }
}
