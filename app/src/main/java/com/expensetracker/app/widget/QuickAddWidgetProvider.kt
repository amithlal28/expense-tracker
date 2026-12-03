package com.expensetracker.app.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.RemoteViews
import com.expensetracker.app.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * "Quick add" widget (4×1, resizable width): an "Add expense" pill plus up to four category
 * shortcuts (your most-used categories this month). Each opens the add-expense sheet straight
 * away, with that category already picked. As many shortcuts show as fit the widget's width.
 */
class QuickAddWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        refresh(context, appWidgetManager, appWidgetIds)
    }

    override fun onAppWidgetOptionsChanged(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int, newOptions: Bundle) {
        refresh(context, appWidgetManager, intArrayOf(appWidgetId))
    }

    private fun refresh(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val pending = goAsync()
        scope.launch {
            try {
                val data = WidgetData.load(context)
                ids.forEach { id ->
                    val width = manager.getAppWidgetOptions(id).getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250)
                    manager.updateAppWidget(id, render(context, data, width))
                }
            } catch (_: Exception) {
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        private val chips = listOf(R.id.qa_cat1, R.id.qa_cat2, R.id.qa_cat3, R.id.qa_cat4)

        fun render(context: Context, data: WidgetSnapshot, widthDp: Int): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_quick_add)
            views.setOnClickPendingIntent(R.id.qa_add, WidgetActions.addExpense(context, null, 200))
            // Pill needs ~120dp (shrinks to "Add" below that); each shortcut takes 52dp.
            val fits = ((widthDp - 20 - 120) / 52).coerceIn(0, chips.size)
            val shortcuts = if (data.signedIn) data.shortcuts.take(fits) else emptyList()
            views.setTextViewText(R.id.qa_add_label, if (widthDp < 170 || shortcuts.size >= 3 && widthDp < 300) "Add" else "Add expense")
            chips.forEachIndexed { i, id ->
                val cat = shortcuts.getOrNull(i)
                if (cat == null) {
                    views.setViewVisibility(id, View.GONE)
                } else {
                    views.setViewVisibility(id, View.VISIBLE)
                    views.setTextViewText(id, cat.emoji)
                    views.setContentDescription(id, "Add ${cat.name} expense")
                    views.setOnClickPendingIntent(id, WidgetActions.addExpense(context, cat.id, 210 + i))
                }
            }
            return views
        }
    }
}
