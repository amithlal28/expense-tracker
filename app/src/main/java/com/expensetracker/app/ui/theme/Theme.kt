package com.expensetracker.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

/** Material components (dialogs, pickers, snackbars, menus) are tinted from the glass palette. */
private fun schemeFor(g: GlassColors): ColorScheme {
    val base = if (g.isDark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = g.primary,
        onPrimary = g.onPrimary,
        primaryContainer = g.primaryContainer,
        onPrimaryContainer = g.textPrimary,
        secondary = g.textSecondary,
        onSecondary = g.onPrimary,
        secondaryContainer = g.primaryContainer,
        onSecondaryContainer = g.textPrimary,
        tertiary = g.textSecondary,
        error = g.danger,
        onError = g.onDanger,
        background = g.base,
        onBackground = g.textPrimary,
        surface = g.dialog,
        onSurface = g.textPrimary,
        surfaceVariant = g.primaryContainer,
        onSurfaceVariant = g.textSecondary,
        surfaceTint = Color.Transparent,
        surfaceContainerLowest = g.dialog,
        surfaceContainerLow = g.dialog,
        surfaceContainer = g.dialog,
        surfaceContainerHigh = g.dialog,
        surfaceContainerHighest = g.primaryContainer,
        inverseSurface = g.textPrimary,
        inverseOnSurface = g.onPrimary,
        inversePrimary = g.onPrimary,
        outline = g.softBorder,
        outlineVariant = g.divider,
        scrim = g.scrim,
    )
}

private val DarkScheme = schemeFor(DarkGlass)
private val LightScheme = schemeFor(LightGlass)

@Composable
fun ExpenseTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    reduceMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    val glass = if (darkTheme) DarkGlass else LightGlass
    val colorScheme = if (darkTheme) DarkScheme else LightScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            // Edge-to-edge: the animated glass background runs behind the system bars.
            @Suppress("DEPRECATION")
            window.statusBarColor = Color.Transparent.toArgb()
            @Suppress("DEPRECATION")
            window.navigationBarColor = Color.Transparent.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(
        LocalGlass provides glass,
        LocalReduceMotion provides reduceMotion,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
