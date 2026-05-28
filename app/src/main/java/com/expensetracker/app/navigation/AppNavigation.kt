package com.expensetracker.app.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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

    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = {
            fadeIn(animationSpec = tween(300)) + slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(300)
            )
        },
        exitTransition = {
            fadeOut(animationSpec = tween(300)) + slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(300)
            )
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(300)) + slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(300)
            )
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(300)) + slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(300)
            )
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
