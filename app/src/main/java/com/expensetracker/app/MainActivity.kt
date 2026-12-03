package com.expensetracker.app

import android.os.Bundle
import android.provider.Settings
import androidx.compose.runtime.remember
import com.expensetracker.app.ui.components.glass.GlassBackground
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
        com.expensetracker.app.ui.theme.BackgroundStore.init(applicationContext)
        // Widget / launcher-shortcut "Add expense" (not replayed after rotation).
        if (savedInstanceState == null) com.expensetracker.app.widget.QuickLaunch.handle(intent)

        setContent {
            // null until the stored preferences load (a few ms): drawing nothing until then avoids
            // flashing the wrong theme on start-up.
            val loaded by userPreferencesRepository.userPreferencesFlow.collectAsState(initial = null)
            val preferences = loaded ?: return@setContent

            val isDarkTheme = when (preferences.themePreference) {
                com.expensetracker.app.data.repository.ThemePreference.DARK -> true
                com.expensetracker.app.data.repository.ThemePreference.LIGHT -> false
                com.expensetracker.app.data.repository.ThemePreference.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
            }

            // System "Remove animations" (animator scale 0) turns off looping/decorative motion.
            val reduceMotion = remember {
                Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
            }

            ExpenseTrackerTheme(darkTheme = isDarkTheme, reduceMotion = reduceMotion) {
                // One shared animated glass backdrop behind every screen (cross-fades on theme change).
                GlassBackground(modifier = Modifier.fillMaxSize()) {
                    AppNavigation(authRepository = authRepository)
                }
            }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        com.expensetracker.app.widget.QuickLaunch.handle(intent)
    }

    override fun onStop() {
        super.onStop()
        // Widgets show this month's totals: refresh them as the user leaves the app.
        com.expensetracker.app.widget.WidgetActions.refreshAll(applicationContext)
    }
}
