package com.expensetracker.app.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.expensetracker.app.data.repository.AuthRepository
import com.expensetracker.app.ui.auth.AuthScreen
import com.expensetracker.app.ui.dashboard.DashboardScreen
import com.expensetracker.app.ui.settings.SettingsScreen

@Composable
fun AppNavigation(
    authRepository: AuthRepository
) {
    val navController = rememberNavController()
    val startDestination: Any = if (authRepository.isSignedIn) DashboardRoute else AuthRoute

    // Widget / shortcut "Add expense": bring the user back to Home, which opens the add sheet.
    val quickAdd = com.expensetracker.app.widget.QuickLaunch.pending
    androidx.compose.runtime.LaunchedEffect(quickAdd) {
        if (quickAdd != null && authRepository.isSignedIn) {
            navController.popBackStack(DashboardRoute, inclusive = false)
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        // Premium, light-weight transitions: a short parallax slide + fade + subtle scale.
        // Screens are transparent over the shared animated background, so only content moves.
        enterTransition = {
            fadeIn(tween(320, delayMillis = 60)) + slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(380, easing = EaseOutCubic),
                initialOffset = { it / 4 }
            ) + scaleIn(tween(380, easing = EaseOutCubic), initialScale = 0.97f)
        },
        exitTransition = {
            fadeOut(tween(200)) + slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(380, easing = EaseOutCubic),
                targetOffset = { it / 10 }
            )
        },
        popEnterTransition = {
            fadeIn(tween(320, delayMillis = 60)) + slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(380, easing = EaseOutCubic),
                initialOffset = { it / 10 }
            )
        },
        popExitTransition = {
            fadeOut(tween(200)) + slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(380, easing = EaseOutCubic),
                targetOffset = { it / 4 }
            ) + scaleOut(tween(380, easing = EaseOutCubic), targetScale = 0.97f)
        }
    ) {
        composable<AuthRoute> {
            AuthScreen(
                onSignInSuccess = {
                    navController.navigate(DashboardRoute) {
                        popUpTo(AuthRoute) { inclusive = true }
                    }
                }
            )
        }

        composable<DashboardRoute> {
            DashboardScreen(
                onSignOut = {
                    navController.navigate(AuthRoute) {
                        popUpTo(DashboardRoute) { inclusive = true }
                    }
                },
                onManageCategories = {
                    navController.navigate(CategoryManagerRoute)
                },
                onNavigateToTransactions = {
                    navController.navigate(TransactionsRoute)
                },
                onNavigateToSettings = {
                    navController.navigate(SettingsRoute)
                },
                onNavigateToBudgetDetails = {
                    navController.navigate(BudgetDetailsRoute)
                }
            )
        }

        composable<CategoryManagerRoute> {
            com.expensetracker.app.ui.categories.CategoryManagerScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable<TransactionsRoute> {
            com.expensetracker.app.ui.transactions.TransactionsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onManageCategories = {
                    navController.navigate(CategoryManagerRoute)
                }
            )
        }

        composable<SettingsRoute> {
            SettingsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToCategoryManager = {
                    navController.navigate(CategoryManagerRoute)
                },
                onNavigateToBudgetSetup = {
                    navController.navigate(BudgetSetupRoute)
                },
                onSignOut = {
                    navController.navigate(AuthRoute) {
                        popUpTo(DashboardRoute) { inclusive = true }
                    }
                }
            )
        }

        composable<BudgetSetupRoute> {
            com.expensetracker.app.ui.budget.BudgetSetupScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable<BudgetDetailsRoute> {
            com.expensetracker.app.ui.budget.BudgetDetailsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToEdit = {
                    navController.navigate(BudgetSetupRoute)
                }
            )
        }
    }
}
