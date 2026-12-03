package com.expensetracker.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp

val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = com.expensetracker.app.R.array.com_google_android_gms_fonts_certs
)

val InterFont = GoogleFont("Inter")

val InterFontFamily = FontFamily(
    Font(googleFont = InterFont, fontProvider = provider, weight = FontWeight.Light),
    Font(googleFont = InterFont, fontProvider = provider, weight = FontWeight.Normal),
    Font(googleFont = InterFont, fontProvider = provider, weight = FontWeight.Medium),
    Font(googleFont = InterFont, fontProvider = provider, weight = FontWeight.SemiBold),
    Font(googleFont = InterFont, fontProvider = provider, weight = FontWeight.Bold),
    Font(googleFont = InterFont, fontProvider = provider, weight = FontWeight.ExtraBold),
)

/**
 * Amounts use Inter too (the design's single typeface); digits are tabular through [AppTypography]
 * and [AppType], which set the "tnum" feature. Kept as a name so existing call sites compile.
 */
val NumberFontFamily = InterFontFamily

private const val TNUM = "tnum"

private fun style(size: Int, line: Int, weight: FontWeight, tracking: Float = 0f) = TextStyle(
    fontFamily = InterFontFamily,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = tracking.sp,
    fontFeatureSettings = TNUM,
)

/**
 * The design's text tokens (Stitch design system). Use these in screens:
 * `Text("Spent this week", style = AppType.sectionLabel, color = g.textSecondary)`.
 */
object AppType {
    /** 32/38 Bold: hero amounts. */
    val display = style(32, 38, FontWeight.Bold, -0.5f)
    /** 20/26 SemiBold: screen titles, sheet titles, section headers ("Spending"). */
    val titleLg = style(20, 26, FontWeight.SemiBold, -0.2f)
    /** 16/22 SemiBold: card titles, names. */
    val titleMd = style(16, 22, FontWeight.SemiBold, -0.1f)
    /** 13/18 SemiBold: section labels, field labels (sentence case, muted). */
    val sectionLabel = style(13, 18, FontWeight.SemiBold)
    /** 15/22 Regular: body text, inputs. */
    val body = style(15, 22, FontWeight.Normal)
    /** 15/22 SemiBold: list row titles. */
    val bodyStrong = style(15, 22, FontWeight.SemiBold)
    /** 14/20 SemiBold: buttons, chips. */
    val labelLg = style(14, 20, FontWeight.SemiBold)
    /** 12/16 SemiBold: small labels, row amounts, selected tabs. */
    val labelMd = style(12, 16, FontWeight.SemiBold)
    /** 12/16 Regular: captions, metadata, unselected tabs. */
    val caption = style(12, 16, FontWeight.Normal)
    /** 11/14 Medium: tiny badges ("left", "Synced"). */
    val labelSm = style(11, 14, FontWeight.Medium)
}

val AppTypography = Typography(
    displayLarge = style(40, 48, FontWeight.Bold, -1f),
    displayMedium = style(32, 38, FontWeight.Bold, -0.5f),
    displaySmall = style(28, 34, FontWeight.Bold, -0.4f),
    headlineLarge = style(24, 30, FontWeight.SemiBold, -0.3f),
    headlineMedium = style(20, 26, FontWeight.SemiBold, -0.2f),
    headlineSmall = style(18, 24, FontWeight.SemiBold, -0.2f),
    titleLarge = style(20, 26, FontWeight.SemiBold, -0.2f),
    titleMedium = style(16, 22, FontWeight.SemiBold, -0.1f),
    titleSmall = style(14, 20, FontWeight.SemiBold),
    bodyLarge = style(15, 22, FontWeight.Normal),
    bodyMedium = style(14, 20, FontWeight.Normal),
    bodySmall = style(12, 16, FontWeight.Normal),
    labelLarge = style(14, 20, FontWeight.SemiBold),
    labelMedium = style(12, 16, FontWeight.SemiBold),
    labelSmall = style(11, 14, FontWeight.Medium),
)
