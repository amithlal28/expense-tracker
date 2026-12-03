package com.expensetracker.app.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.View
import android.widget.RemoteViews
import com.expensetracker.app.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * "Spending this month" widget (4×2, resizable): month total, expense count, a donut of the
 * category split, the top three categories, and an Add button that opens the add-expense sheet.
 * Tapping anywhere else opens the app. Follows the system light/dark mode.
 */
class ExpenseWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pending = goAsync()
        scope.launch {
            try {
                val data = WidgetData.load(context)
                appWidgetIds.forEach { id -> appWidgetManager.updateAppWidget(id, render(context, data)) }
            } catch (_: Exception) {
                // Keep whatever the widget showed last.
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        private val rows = listOf(
            Triple(R.id.widget_cat_row1, R.id.widget_cat_dot1, R.id.widget_cat_name1) to R.id.widget_cat_amount1,
            Triple(R.id.widget_cat_row2, R.id.widget_cat_dot2, R.id.widget_cat_name2) to R.id.widget_cat_amount2,
            Triple(R.id.widget_cat_row3, R.id.widget_cat_dot3, R.id.widget_cat_name3) to R.id.widget_cat_amount3,
        )

        fun render(context: Context, data: WidgetSnapshot): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_expense)
            views.setOnClickPendingIntent(R.id.widget_root, WidgetActions.openApp(context, 100))
            views.setOnClickPendingIntent(R.id.widget_add, WidgetActions.addExpense(context, null, 101))

            if (!data.signedIn) {
                views.setTextViewText(R.id.widget_total, "Sign in")
                views.setTextViewText(R.id.widget_subtitle, "Open the app to start tracking")
                rows.forEach { (ids, _) -> views.setViewVisibility(ids.first, View.GONE) }
                views.setImageViewBitmap(R.id.widget_pie_chart, donut(context, data))
                return views
            }

            views.setTextViewText(R.id.widget_total, data.money(data.total))
            views.setTextViewText(
                R.id.widget_subtitle,
                when (data.count) {
                    0 -> "No expenses yet"
                    1 -> "1 expense"
                    else -> "${data.count} expenses"
                }
            )
            rows.forEachIndexed { i, (ids, amountId) ->
                val cat = data.spent.getOrNull(i)
                if (cat == null) {
                    views.setViewVisibility(ids.first, View.GONE)
                } else {
                    views.setViewVisibility(ids.first, View.VISIBLE)
                    views.setInt(ids.second, "setColorFilter", cat.color)
                    views.setTextViewText(ids.third, "${cat.emoji} ${cat.name}")
                    views.setTextViewText(amountId, data.money(cat.total))
                }
            }
            views.setImageViewBitmap(R.id.widget_pie_chart, donut(context, data))
            return views
        }

        /** Donut of the category split: butt caps with small gaps, on a recessed track. */
        private fun donut(context: Context, data: WidgetSnapshot): Bitmap {
            val size = 288
            val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            val stroke = 34f
            val pad = stroke / 2f + 4f
            val rect = RectF(pad, pad, size - pad, size - pad)
            val night = WidgetActions.isNight(context)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = stroke
                strokeCap = Paint.Cap.BUTT
            }
            paint.color = if (night) 0x4D000000 else 0x141C1917
            canvas.drawArc(rect, 0f, 360f, false, paint)

            val total = data.spent.sumOf { it.total }
            if (total <= 0.0) return bitmap
            val gap = if (data.spent.size > 1) 3f else 0f
            val available = 360f - gap * data.spent.size
            var start = -90f
            data.spent.forEach { cat ->
                val sweep = maxOf((cat.total / total * available).toFloat(), 2f)
                paint.color = cat.color
                canvas.drawArc(rect, start, sweep, false, paint)
                start += sweep + gap
            }
            return bitmap
        }
    }
}
