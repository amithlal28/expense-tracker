package com.expensetracker.app.ui.theme

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/** The backdrops a user can pick in Settings → Appearance → Background. */
enum class AppBackground(val label: String) {
    LivingRoom("Living room"),
    Aurora("Aurora"),
    Dusk("Dusk"),
    Ocean("Ocean"),
    Forest("Forest"),
    Plain("Plain"),
    Custom("Your photo");

    companion object {
        /** Presets shown as tiles (Custom is offered separately as "Choose photo"). */
        val presets = entries.filter { it != Custom }
    }
}

/**
 * UI-only preference for the app backdrop (kept out of the data layer on purpose: it is a
 * device-local look-and-feel choice). Backed by SharedPreferences; exposed as Compose state so
 * the background swaps instantly everywhere.
 */
object BackgroundStore {
    private const val PREFS = "ui_appearance"
    private const val KEY_BG = "background"
    private const val KEY_BLUR = "custom_blur"
    private const val FILE_SHARP = "custom_background.jpg"
    private const val FILE_BLUR = "custom_background_blur.jpg"

    var selected by mutableStateOf(AppBackground.LivingRoom)
        private set
    /** Show the user's photo softened (default) or sharp. */
    var blurCustom by mutableStateOf(true)
        private set
    /** Bumped whenever a new photo is imported, so loaders reload. */
    var customVersion by mutableIntStateOf(0)
        private set

    private var initialised = false

    fun init(context: Context) {
        if (initialised) return
        initialised = true
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val stored = p.getString(KEY_BG, null)
        selected = AppBackground.entries.firstOrNull { it.name == stored } ?: AppBackground.LivingRoom
        blurCustom = p.getBoolean(KEY_BLUR, true)
        if (selected == AppBackground.Custom && !hasCustomPhoto(context)) selected = AppBackground.LivingRoom
    }

    fun select(context: Context, background: AppBackground) {
        if (background == AppBackground.Custom && !hasCustomPhoto(context)) return
        selected = background
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_BG, background.name).apply()
    }

    fun setBlur(context: Context, blur: Boolean) {
        blurCustom = blur
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_BLUR, blur).apply()
    }

    fun hasCustomPhoto(context: Context): Boolean = File(context.filesDir, FILE_SHARP).exists()

    fun customFile(context: Context, blurred: Boolean): File =
        File(context.filesDir, if (blurred) FILE_BLUR else FILE_SHARP)

    /**
     * Copies the picked image into app storage (downscaled), plus a pre-blurred copy so the
     * blurred backdrop costs nothing at runtime on any API level. Selects it on success.
     */
    suspend fun importPhoto(context: Context, uri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val resolver = context.contentResolver
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext false
            var sample = 1
            while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= 1600) sample *= 2
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            val decoded = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
                ?: return@withContext false
            val sharp = decoded.scaledToMax(1600)
            // Cheap, smooth blur: shrink hard, then scale back up with bilinear filtering (twice).
            val tiny = sharp.scaledToMax(48)
            val mid = Bitmap.createScaledBitmap(tiny, tiny.width * 4, tiny.height * 4, true)
            val blurred = Bitmap.createScaledBitmap(mid, mid.width * 3, mid.height * 3, true)
            FileOutputStream(customFile(context, false)).use { sharp.compress(Bitmap.CompressFormat.JPEG, 88, it) }
            FileOutputStream(customFile(context, true)).use { blurred.compress(Bitmap.CompressFormat.JPEG, 90, it) }
            withContext(Dispatchers.Main) {
                customVersion++
                select(context, AppBackground.Custom)
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun Bitmap.scaledToMax(max: Int): Bitmap {
        val longest = maxOf(width, height)
        if (longest <= max) return this
        val f = max.toFloat() / longest
        return Bitmap.createScaledBitmap(this, (width * f).toInt().coerceAtLeast(1), (height * f).toInt().coerceAtLeast(1), true)
    }
}
