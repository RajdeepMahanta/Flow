package com.rajdeep.flow.presentation.ui.profile

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.rajdeep.flow.presentation.navigation.NavigationRoutes
import com.rajdeep.flow.presentation.ui.main.components.FlowFloatingActionButton
import com.rajdeep.flow.presentation.ui.main.components.FlowTopAppBar
import com.rajdeep.flow.presentation.ui.profile.components.ProfileHeader
import com.rajdeep.flow.presentation.ui.profile.components.TopRightStatusDropdown
import com.rajdeep.flow.presentation.viewmodel.ProfileViewModel

/**
 * A screen that displays a user's profile.
 *
 * @param navController The NavController for handling navigation.
 * @param userId The ID of the user whose profile is being viewed.
 * @param profileViewModel The ViewModel that manages profile state.
 */
@Composable
fun ProfileScreen(
    navController: NavController,
    userId: String,
    profileViewModel: ProfileViewModel = hiltViewModel()
) {
    // Load the profile data when the screen is first composed.
    LaunchedEffect(userId) {
        profileViewModel.loadUserProfile(userId)
    }

    // Use the correct state that has access to the status functionality
    val uiState by profileViewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            FlowTopAppBar(
                title = "Profile",
                canNavigateBack = true,
                onNavigateUp = { navController.popBackStack() },
                actions = {
                    // Add status dropdown to top right corner
                    if (uiState.user != null) {
                        TopRightStatusDropdown(
                            currentStatus = uiState.user!!.status,
                            onStatusChange = { newStatus ->
                                profileViewModel.onStatusChanged(newStatus)
                            }
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            // TODO: Add logic to only show the FAB if the user is viewing their own profile.
            FlowFloatingActionButton(
                onClick = { navController.navigate(NavigationRoutes.EDIT_PROFILE) },
                icon = Icons.Default.Edit,
                contentDescription = "Edit Profile"
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            when {
                uiState.isLoadingUser -> {
                    CircularProgressIndicator()
                }
                uiState.user != null -> {
                    Column(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        ProfileHeader(
                            user = uiState.user!!,
                            onStatusChange = { newStatus ->
                                profileViewModel.onStatusChanged(newStatus)
                            }
                        )
                        // TODO: Add more profile details here, like mutual servers, friends, etc.
                    }
                }
                else -> {
                    Text(text = "Failed to load profile")
                }
            }
        }
    }
}
