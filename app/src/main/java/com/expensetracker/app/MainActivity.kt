package com.expensetracker.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.expensetracker.app.data.repository.AuthRepository
import com.expensetracker.app.navigation.AppNavigation
import com.expensetracker.app.ui.theme.ExpenseTrackerTheme
import dagger.hilt.android.AndroidEntryPoint
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var authRepository: AuthRepository

    @Inject
    lateinit var userPreferencesRepository: com.expensetracker.app.data.repository.UserPreferencesRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val preferences by userPreferencesRepository.userPreferencesFlow.collectAsState(
                initial = com.expensetracker.app.data.repository.UserPreferences(
                    themePreference = com.expensetracker.app.data.repository.ThemePreference.SYSTEM,
                    selectedFilter = com.expensetracker.app.data.repository.ExpenseFilter.THIS_MONTH,
                    selectedCategoryIds = emptySet()
                )
            )

            val isDarkTheme = when (preferences.themePreference) {
                com.expensetracker.app.data.repository.ThemePreference.DARK -> true
                com.expensetracker.app.data.repository.ThemePreference.LIGHT -> false
                com.expensetracker.app.data.repository.ThemePreference.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
            }

            ExpenseTrackerTheme(darkTheme = isDarkTheme) {
                val backgroundBrush = if (isDarkTheme) {
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(
                            androidx.compose.ui.graphics.Color(0xFF0F172A), // Very Dark Blue
                            androidx.compose.ui.graphics.Color(0xFF020617)  // Near Black
                        )
                    )
                } else {
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(
                            androidx.compose.ui.graphics.Color(0xFFE2E8F0), // Cool Slate 200
                            androidx.compose.ui.graphics.Color(0xFFCBD5E1)  // Cool Slate 300
                        )
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(backgroundBrush)
                ) {
                    AppNavigation(authRepository = authRepository)
                }
            }
        }
    }
}
