package com.rajdeep.flow.presentation.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.rajdeep.flow.presentation.navigation.navigateToAuthGraph
import com.rajdeep.flow.presentation.navigation.navigateToMainGraph
import com.rajdeep.flow.presentation.viewmodel.AuthViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.firstOrNull

/**
 * A composable function that represents the splash screen of the application.
 *
 * This screen is the first thing the user sees. It's responsible for handling
 * initial setup and navigation logic, such as checking the user's authentication state.
 *
 * @param navController The NavHostController for handling navigation.
 * @param authViewModel The ViewModel responsible for authentication state.
 */
@Composable
fun SplashScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel = hiltViewModel()
) {
    // A LaunchedEffect will run its block of code when the composable first enters
    // the composition. The `true` key means it will only run once.
    LaunchedEffect(key1 = true) {
        // Add a small delay to prevent the screen from just flashing.
        delay(1500)

        // Check the current user's authentication state.
        val currentUser = authViewModel.getCurrentUserUseCase().firstOrNull()
        if (currentUser != null) {
            // If user is logged in, navigate to the main part of the app.
            navController.navigateToMainGraph()
        } else {
            // If no user is logged in, navigate to the authentication flow.
            navController.navigateToAuthGraph()
        }
    }

    // The UI for the splash screen.
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        // You can place your app logo here. For now, we'll use a progress indicator.
        CircularProgressIndicator(
            color = MaterialTheme.colorScheme.primary
        )
    }
}
