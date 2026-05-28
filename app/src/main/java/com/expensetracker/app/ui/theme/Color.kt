package com.expensetracker.app.ui.theme

import androidx.compose.ui.graphics.Color

val GradientStart = Color(0xFF3F51B5)          // Indigo
val GradientEnd = Color(0xFF111111)            // Black
val GradientMid = Color(0xFF3E8BFF)            // Mid Blue

val DarkGradient1 = Color(0xFF6A1B9A)          // Deep Purple
val DarkGradient2 = Color(0xFF9C27B0)          // Purple
val DarkGradient3 = Color(0xFFE040FB)          // Bright Violet

val LightGradient1 = Color(0xFFCE93D8)         // Light Mauve
val LightGradient2 = Color(0xFFE1BEE7)         // Light Lavender
val LightGradient3 = Color(0xFFF3E5F5)         // Very Light Purple

// ── Surface & Background Colors (Liquid Glass) ───────────────────────
val DarkBackground = Color.Black               // The image handles the actual background
val DarkSurface = Color(0x14FFFFFF)            // 8% White for dark cards
val DarkSurfaceVariant = Color(0x1EFFFFFF)     // 12% White for elevated cards
val DarkSurfaceHigh = Color(0x28FFFFFF)        // 16% White
val DarkBorder = Color(0x26FFFFFF)             // 15% White for borders
val DarkCardGlow = Color(0x00FFFFFF)           // No artificial glow, let the bg shine

// ── Text Colors ──────────────────────────────────────────────────────
val TextPrimary = Color(0xFFFFFFFF)
val TextSecondary = Color(0x99FFFFFF)          // 60% White
val TextTertiary = Color(0x66FFFFFF)           // 40% White

// ── Accent / Brand ───────────────────────────────────────────────────
val AccentPrimary = Color(0xFF29D6E6)          // Bright Cyan (matches switch in photo)
val AccentPrimaryVariant = Color(0xFF00D2FF)
val AccentSecondary = Color(0xFF7B61FF)        // Purple
val AccentError = Color(0xFFFF6B6B)
val AccentSuccess = Color(0xFF4ADE80)
val AccentWarning = Color(0xFFFBBF24)

// ── Category Colors (Vibrant, distinct, harmonious) ──────────────────
val CategoryPersonal = Color(0xFF7B61FF)       // Violet
val CategoryEMI = Color(0xFFFF6B6B)            // Coral
val CategorySavings = Color(0xFF4ADE80)        // Emerald
val CategoryFood = Color(0xFFFBBF24)           // Amber
val CategoryHome = Color(0xFF2DD4BF)           // Teal
val CategoryPetrol = Color(0xFFA78BFA)         // Purple
val CategoryGames = Color(0xFFF472B6)          // Pink

// ── Material 3 Scheme Colors ─────────────────────────────────────────
val md_theme_dark_primary = AccentPrimary
val md_theme_dark_onPrimary = Color(0xFFFFFFFF)
val md_theme_dark_primaryContainer = Color(0xFF352F78)
val md_theme_dark_onPrimaryContainer = Color(0xFFE0DBFF)
val md_theme_dark_secondary = Color(0xFFA0A3B5)
val md_theme_dark_onSecondary = Color(0xFF1A1A1A)
val md_theme_dark_secondaryContainer = DarkSurfaceVariant
val md_theme_dark_onSecondaryContainer = TextPrimary
val md_theme_dark_tertiary = Color(0xFF2DD4BF)
val md_theme_dark_onTertiary = Color(0xFF0F0F0F)
val md_theme_dark_error = AccentError
val md_theme_dark_onError = Color(0xFF1A1A1A)
val md_theme_dark_errorContainer = Color(0xFF5C1A1A)
val md_theme_dark_onErrorContainer = Color(0xFFFFDAD6)
val md_theme_dark_background = DarkBackground
val md_theme_dark_onBackground = TextPrimary
val md_theme_dark_surface = DarkSurface
val md_theme_dark_onSurface = TextPrimary
val md_theme_dark_surfaceVariant = DarkSurfaceVariant
val md_theme_dark_onSurfaceVariant = TextSecondary
val md_theme_dark_outline = DarkBorder
val md_theme_dark_outlineVariant = Color(0xFF2A2D40)

// ── Surface & Background Colors (Light Mode) ─────────────────────────
val LightBackground = Color(0xFFF7F8FC)        // Cool off-white
val LightSurface = Color(0xFFFFFFFF)           // White card
val LightSurfaceVariant = Color(0xFFF0F1F6)    // Elevated surface
val LightBorder = Color(0xFFE2E4ED)            // Subtle borders
val LightCardGlow = Color(0xFF7B61FF)          // Glow accent for cards

// ── Text Colors (Light Mode) ─────────────────────────────────────────
val TextPrimaryLight = Color(0xFF0F1117)
val TextSecondaryLight = Color(0xFF4B5068)
val TextTertiaryLight = Color(0xFF9CA0B5)

// ── Material 3 Scheme Colors (Light) ─────────────────────────────────
val md_theme_light_primary = AccentPrimary
val md_theme_light_onPrimary = Color(0xFFFFFFFF)
val md_theme_light_primaryContainer = Color(0xFFE8E3FF)
val md_theme_light_onPrimaryContainer = Color(0xFF201666)
val md_theme_light_secondary = Color(0xFF4B5068)
val md_theme_light_onSecondary = Color(0xFFFFFFFF)
val md_theme_light_secondaryContainer = LightSurfaceVariant
val md_theme_light_onSecondaryContainer = TextPrimaryLight
val md_theme_light_tertiary = Color(0xFF2DD4BF)
val md_theme_light_onTertiary = Color(0xFFFFFFFF)
val md_theme_light_error = AccentError
val md_theme_light_onError = Color(0xFFFFFFFF)
val md_theme_light_errorContainer = Color(0xFFFFDAD6)
val md_theme_light_onErrorContainer = Color(0xFF410002)
val md_theme_light_background = LightBackground
val md_theme_light_onBackground = TextPrimaryLight
val md_theme_light_surface = LightSurface
val md_theme_light_onSurface = TextPrimaryLight
val md_theme_light_surfaceVariant = LightSurfaceVariant
val md_theme_light_onSurfaceVariant = TextSecondaryLight
val md_theme_light_outline = LightBorder
val md_theme_light_outlineVariant = Color(0xFFD1D4E0)
