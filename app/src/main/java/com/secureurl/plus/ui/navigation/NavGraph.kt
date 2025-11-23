package com.secureurl.plus.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.secureurl.plus.ui.screens.*
import com.secureurl.plus.ui.viewmodel.UrlViewModel

sealed class Screen(val route: String) {
    object Welcome : Screen("welcome")
    object Home : Screen("home")
    object Result : Screen("result")
    object History : Screen("history")
    object Analytics : Screen("analytics/{shortCode}") {
        fun createRoute(shortCode: String) = "analytics/$shortCode"
    }
    object Redirect : Screen("redirect/{shortCode}") {
        fun createRoute(shortCode: String) = "redirect/$shortCode"
    }
}

@Composable
fun NavGraph(
    navController: NavHostController,
    viewModel: UrlViewModel
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Welcome.route
    ) {
        composable(Screen.Welcome.route) {
            WelcomeScreen(
                onStart = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                }
            )
        }
        
        composable(Screen.Home.route) {
            HomeScreen(
                viewModel = viewModel,
                onNavigateToHistory = {
                    navController.navigate(Screen.History.route)
                },
                onNavigateToResult = {
                    navController.navigate(Screen.Result.route)
                }
            )
        }
        
        composable(Screen.Result.route) {
            ResultScreen(
                viewModel = viewModel,
                onBack = {
                    navController.popBackStack()
                },
                onTestLink = { shortCode ->
                    navController.navigate(Screen.Redirect.createRoute(shortCode))
                }
            )
        }
        
        composable(Screen.History.route) {
            HistoryScreen(
                viewModel = viewModel,
                onBack = {
                    navController.popBackStack()
                },
                onNavigateToAnalytics = { shortCode ->
                    navController.navigate(Screen.Analytics.createRoute(shortCode))
                },
                onTestLink = { shortCode ->
                    navController.navigate(Screen.Redirect.createRoute(shortCode))
                }
            )
        }
        
        composable(
            route = Screen.Analytics.route,
            arguments = listOf(navArgument("shortCode") { type = NavType.StringType })
        ) { backStackEntry ->
            val shortCode = backStackEntry.arguments?.getString("shortCode") ?: ""
            AnalyticsScreen(
                shortCode = shortCode,
                onBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(
            route = Screen.Redirect.route,
            arguments = listOf(navArgument("shortCode") { type = NavType.StringType })
        ) { backStackEntry ->
            val shortCode = backStackEntry.arguments?.getString("shortCode") ?: ""
            val url by viewModel.allUrls.collectAsState()
            val targetUrl = url.find { it.shortCode == shortCode }
            
            RedirectScreen(
                shortCode = shortCode,
                url = targetUrl,
                onVerifyPassword = { password ->
                    kotlinx.coroutines.runBlocking {
                        viewModel.verifyPassword(shortCode, password)
                    }
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
