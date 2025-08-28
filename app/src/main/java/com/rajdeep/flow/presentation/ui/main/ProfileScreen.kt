package com.rajdeep.flow.presentation.ui.main

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.border
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.vector.RenderVectorGroup
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.google.firebase.auth.FirebaseUser
import com.rajdeep.flow.presentation.navigation.NavigationRoutes
import com.rajdeep.flow.presentation.ui.profile.components.TopRightStatusDropdown
import com.rajdeep.flow.presentation.viewmodel.AuthScreenState
import com.rajdeep.flow.presentation.viewmodel.AuthViewModel
import com.rajdeep.flow.presentation.viewmodel.ProfileViewModel
import kotlinx.coroutines.flow.firstOrNull

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel = hiltViewModel(),
    profileViewModel: ProfileViewModel = hiltViewModel()
) {
    val currentProfileUiState by profileViewModel.uiState.collectAsState()
    val authState by authViewModel.authState.collectAsState()
    var currentUserId by remember { mutableStateOf<String?>(null) }

    val lifecycleOwner = LocalLifecycleOwner.current

    // Effect to get current user ID and ensure profile loads on initial composition or user change
    LaunchedEffect(key1 = authViewModel, key2 = authState) {
        val firebaseUser: FirebaseUser? = authViewModel.getCurrentUserUseCase().firstOrNull()
        if (firebaseUser != null) {
            if (currentUserId != firebaseUser.uid) { // Load only if user ID changes or is first load
                currentUserId = firebaseUser.uid
                profileViewModel.loadUserProfile(firebaseUser.uid)
            }
        } else {
            currentUserId = null
            if (navController.currentDestination?.route != NavigationRoutes.LOGIN &&
                navController.currentDestination?.route != NavigationRoutes.REGISTER
            ) {
                navController.navigate(NavigationRoutes.AUTH_GRAPH) {
                    popUpTo(NavigationRoutes.MAIN_GRAPH) { inclusive = true }
                }
            }
        }
    }

    // Effect to handle navigation when auth state becomes unauthenticated
    LaunchedEffect(authState) {
        if (authState is AuthScreenState.Unauthenticated) {
            if (navController.currentDestination?.route != NavigationRoutes.LOGIN &&
                navController.currentDestination?.route != NavigationRoutes.REGISTER
            ) {
                navController.navigate(NavigationRoutes.AUTH_GRAPH) {
                    popUpTo(NavigationRoutes.MAIN_GRAPH) { inclusive = true }
                }
            }
        }
    }

    // Effect to reload profile when the screen is resumed
    DisposableEffect(lifecycleOwner, currentUserId) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                currentUserId?.let {
                    Log.d("ProfileScreen", "Resumed. Reloading profile for user: $it")
                    profileViewModel.loadUserProfile(it)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Scaffold(
        // topBar parameter removed
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues) // Apply padding from scaffold, now without top bar padding
                    .verticalScroll(rememberScrollState())
            ) {
                if (currentUserId == null && !currentProfileUiState.isLoadingUser && authState !is AuthScreenState.Loading) {
                    // Not logged in state
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Not logged in.", style = MaterialTheme.typography.bodyLarge)
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = {
                                navController.navigate(NavigationRoutes.AUTH_GRAPH) {
                                    popUpTo(NavigationRoutes.MAIN_GRAPH) { inclusive = true }
                                }
                            }) {
                                Text("Go to Login")
                            }
                        }
                    }
                } else if (currentProfileUiState.isLoadingUser) {
                    // Loading state
                    Box(
                        modifier = Modifier.fillMaxSize().padding(top = 100.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else if (currentProfileUiState.user != null) {
                    val user = currentProfileUiState.user!!

                    // Headboard and Avatar Section
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp) // Height for the headboard area
                    ) {
                        // Headboard (Placeholder)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                                ) // Placeholder color
                            // In a real app, this would be an AsyncImage for user's banner
                        )

                        // Avatar
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(user.avatarUrl.takeIf { !it.isNullOrBlank() })
                                .crossfade(true)
                                .build(),
                            placeholder = rememberVectorPainter(
                                defaultWidth = Icons.Filled.AccountCircle.defaultWidth,
                                defaultHeight = Icons.Filled.AccountCircle.defaultHeight,
                                viewportWidth = Icons.Filled.AccountCircle.viewportWidth,
                                viewportHeight = Icons.Filled.AccountCircle.viewportHeight,
                                name = Icons.Filled.AccountCircle.name,
                                tintColor = MaterialTheme.colorScheme.onSurfaceVariant, // Applied grey tint
                                tintBlendMode = BlendMode.SrcIn,
                                autoMirror = Icons.Filled.AccountCircle.autoMirror,
                            ) { _, _ -> RenderVectorGroup(group = Icons.Filled.AccountCircle.root) },
                            error = rememberVectorPainter(
                                defaultWidth = Icons.Filled.AccountCircle.defaultWidth,
                                defaultHeight = Icons.Filled.AccountCircle.defaultHeight,
                                viewportWidth = Icons.Filled.AccountCircle.viewportWidth,
                                viewportHeight = Icons.Filled.AccountCircle.viewportHeight,
                                name = Icons.Filled.AccountCircle.name,
                                tintColor = MaterialTheme.colorScheme.onSurfaceVariant, // Applied grey tint
                                tintBlendMode = BlendMode.SrcIn,
                                autoMirror = Icons.Filled.AccountCircle.autoMirror,
                            ) { _, _ -> RenderVectorGroup(group = Icons.Filled.AccountCircle.root) },
                            contentDescription = "User Avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .padding(start = 16.dp, top = 85.dp)
                                .size(100.dp)
                                .clip(CircleShape)
                                .border(3.dp, MaterialTheme.colorScheme.surface, CircleShape)
                                .align(Alignment.TopStart)
                        )
                    }


                    // User Info and Status Section (same line)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Username and Email on the left
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = user.username,
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = user.email,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Status dropdown on the right
                        TopRightStatusDropdown(
                            currentStatus = user.status,
                            onStatusChange = { newStatus ->
                                profileViewModel.onStatusChanged(newStatus)
                            }
                        )
                    }


                    // Action Buttons Section
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.Start // Align text to the start
                    ) {
                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                navController.navigate(NavigationRoutes.EDIT_PROFILE)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                Icons.Filled.Edit,
                                contentDescription = "Edit Profile",
                                modifier = Modifier.size(ButtonDefaults.IconSize)
                            )
                            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                            Text("Edit Profile")
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedButton(
                            onClick = {
                                authViewModel.onLogout()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                            )
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Logout",
                                modifier = Modifier.size(ButtonDefaults.IconSize)
                            )
                            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                            Text("Logout")
                        }
                    }
                } else {
                    // Error loading profile state
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Could not load profile. Please try again.",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = {
                                authViewModel.onLogout()
                            }) {
                                Text("Logout")
                            }
                        }
                    }
                }
            }
        }
    }
}