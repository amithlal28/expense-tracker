package com.expensetracker.app.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.widget.RemoteViews
import com.expensetracker.app.R
import com.expensetracker.app.data.repository.dataStore
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.Calendar

class ExpenseWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        fun updateAppWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_expense)
            val auth = FirebaseAuth.getInstance()
            val userId = auth.currentUser?.uid

            if (userId == null) {
                views.setTextViewText(R.id.widget_title, "Please Log In")
                appWidgetManager.updateAppWidget(appWidgetId, views)
                return
            }

            views.setTextViewText(R.id.widget_title, "Loading...")
            appWidgetManager.updateAppWidget(appWidgetId, views)

            CoroutineScope(Dispatchers.IO).launch {
                try {
                    // Read currency symbol from DataStore
                    val currencySymbol = try {
                        val prefs = context.dataStore.data.first()
                        val key = androidx.datastore.preferences.core.stringPreferencesKey("currency_symbol")
                        prefs[key] ?: "₹"
                    } catch (_: Exception) { "₹" }

                    val firestore = FirebaseFirestore.getInstance()
                    
                    val categoriesSnapshot = firestore.collection("users").document(userId).collection("categories")
                        .get(Source.CACHE).await()
                    
                    val categoryColorMap = mutableMapOf<String, Int>()
                    for (doc in categoriesSnapshot.documents) {
                        val colorHex = doc.getString("colorHex") ?: "#4ade80"
                        val parsedColor = try {
                            android.graphics.Color.parseColor(colorHex)
                        } catch (e: Exception) {
                            Color.GREEN
                        }
                        categoryColorMap[doc.id] = parsedColor
                    }

                    val calendar = Calendar.getInstance()
                    calendar.set(Calendar.DAY_OF_MONTH, 1)
                    calendar.set(Calendar.HOUR_OF_DAY, 0)
                    calendar.set(Calendar.MINUTE, 0)
                    calendar.set(Calendar.SECOND, 0)
                    calendar.set(Calendar.MILLISECOND, 0)
                    val startOfMonth = Timestamp(calendar.time)

                    val expensesSnapshot = firestore.collection("users").document(userId).collection("expenses")
                        .whereGreaterThanOrEqualTo("date", startOfMonth)
                        .get(Source.CACHE).await()

                    var totalAmount = 0.0
                    val categoryTotals = mutableMapOf<String, Double>()

                    for (doc in expensesSnapshot.documents) {
                        val amount = doc.getDouble("amount") ?: 0.0
                        val catId = doc.getString("categoryId") ?: ""
                        totalAmount += amount
                        categoryTotals[catId] = (categoryTotals[catId] ?: 0.0) + amount
                    }

                    val bitmap = createPieChartBitmap(categoryTotals, categoryColorMap, totalAmount, currencySymbol)

                    launch(Dispatchers.Main) {
                        views.setTextViewText(R.id.widget_title, "This Month")
                        views.setImageViewBitmap(R.id.widget_pie_chart, bitmap)
                        appWidgetManager.updateAppWidget(appWidgetId, views)
                    }

                } catch (e: Exception) {
                    launch(Dispatchers.Main) {
                        views.setTextViewText(R.id.widget_title, "Error loading data")
                        appWidgetManager.updateAppWidget(appWidgetId, views)
                    }
                }
            }
        }

        private fun createPieChartBitmap(
            categoryTotals: Map<String, Double>, 
            categoryColors: Map<String, Int>, 
            totalAmount: Double,
            currencySymbol: String = "₹"
        ): Bitmap {
            val size = 500
            val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            
            val strokeWidth = 45f
            val padding = strokeWidth / 2f + 10f
            
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                this.strokeWidth = strokeWidth
                strokeCap = Paint.Cap.BUTT
            }

            if (totalAmount == 0.0) {
                paint.color = Color.DKGRAY
                canvas.drawCircle(size / 2f, size / 2f, (size / 2f) - padding, paint)
                return bitmap
            }

            val rect = RectF(padding, padding, size - padding, size - padding)
            var startAngle = -90f

            for ((catId, amount) in categoryTotals.entries.sortedByDescending { it.value }) {
                val sweepAngle = ((amount / totalAmount) * 360).toFloat()
                paint.color = categoryColors[catId] ?: Color.GREEN
                canvas.drawArc(rect, startAngle, sweepAngle, false, paint)
                startAngle += sweepAngle
            }

            val exactAmountString = java.text.NumberFormat.getIntegerInstance().format(totalAmount.toInt())
            val formattedAmount = "$currencySymbol$exactAmountString"

            var scaledTextSize = 90f
            if (formattedAmount.length > 7) scaledTextSize = 75f
            if (formattedAmount.length > 9) scaledTextSize = 60f

            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = scaledTextSize
                textAlign = Paint.Align.CENTER
                isFakeBoldText = true
            }
            
            val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#A0A0A0")
                textSize = 36f
                textAlign = Paint.Align.CENTER
            }

            canvas.drawText(formattedAmount, size / 2f, size / 2f + 15f, textPaint)
            canvas.drawText("Total Amount", size / 2f, size / 2f + 80f, labelPaint)

            return bitmap
        }
    }
}
