package com.azeem.worktracker.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.azeem.worktracker.ui.auth.AuthViewModel
import com.azeem.worktracker.ui.auth.LoginScreen
import com.azeem.worktracker.ui.settings.SettingsScreen
import com.azeem.worktracker.ui.tracker.TrackerScreen

/** All navigation destinations in the app. */
sealed class Screen(val route: String) {
    data object Login    : Screen("login")
    data object Tracker  : Screen("tracker")
    data object Settings : Screen("settings")
}

/**
 * Root navigation composable. Shows Login when no user is signed in,
 * Tracker otherwise.
 */
@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController(),
) {
    val authViewModel: AuthViewModel = hiltViewModel()
    val currentUser by authViewModel.currentUser.collectAsState()

    val startDestination = if (currentUser != null) Screen.Tracker.route else Screen.Login.route

    NavHost(
        navController    = navController,
        startDestination = startDestination,
        enterTransition  = { slideInHorizontally(initialOffsetX = { it }) + fadeIn() },
        exitTransition   = { slideOutHorizontally(targetOffsetX = { -it }) + fadeOut() },
        popEnterTransition  = { slideInHorizontally(initialOffsetX = { -it }) + fadeIn() },
        popExitTransition   = { slideOutHorizontally(targetOffsetX = { it }) + fadeOut() },
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Tracker.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Tracker.route) {
            TrackerScreen(
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                },
                onSignOut = {
                    authViewModel.signOut()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Tracker.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() },
                onSignOut = {
                    authViewModel.signOut()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}
