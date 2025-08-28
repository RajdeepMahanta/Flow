package com.rajdeep.flow.presentation.ui.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.rajdeep.flow.presentation.ui.auth.components.AuthTextField
import com.rajdeep.flow.presentation.ui.main.components.FlowTopAppBar
import com.rajdeep.flow.presentation.ui.profile.components.AvatarPicker
import com.rajdeep.flow.presentation.viewmodel.EditProfileEvent
import com.rajdeep.flow.presentation.viewmodel.EditProfileUiState
import com.rajdeep.flow.presentation.viewmodel.ProfileViewModel
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    navController: NavController,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    // Activity result launcher for picking an image from the gallery
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        viewModel.onAvatarUriChanged(uri)
    }

    LaunchedEffect(key1 = Unit) {
        viewModel.eventFlow.collectLatest {
            event ->
            when (event) {
                is EditProfileEvent.SaveChangesSuccess -> {
                    snackbarHostState.showSnackbar(
                        message = "Profile updated successfully!",
                        duration = SnackbarDuration.Short
                    )
                    navController.popBackStack()
                }
                is EditProfileEvent.Error -> {
                    snackbarHostState.showSnackbar(
                        message = event.message,
                        duration = SnackbarDuration.Long
                    )
                }
                is EditProfileEvent.ReAuthenticationRequired -> {
                    snackbarHostState.showSnackbar(
                        message = event.message,
                        duration = SnackbarDuration.Long
                    )
                }
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            FlowTopAppBar(
                title = "Edit Profile",
                canNavigateBack = true,
                onNavigateUp = { navController.popBackStack() }
            )
        }
    ) { paddingValues ->
        if (uiState.isLoadingUser) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AvatarPicker(
                    currentAvatarUrl = uiState.avatarUrl,
                    selectedImageUri = uiState.selectedImageUri,
                    onAvatarClick = { imagePickerLauncher.launch("image/*") }
                )

                // Remove Profile Picture Button
                if (uiState.avatarUrl != null || uiState.selectedImageUri != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { viewModel.onRemoveAvatar() },
                        modifier = Modifier.wrapContentWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Remove profile picture",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Remove Profile Picture")
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                AuthTextField(
                    value = uiState.username,
                    onValueChange = viewModel::onUsernameChanged,
                    labelText = "Username",
                    keyboardType = KeyboardType.Text
                )
                Spacer(modifier = Modifier.height(16.dp))

                AuthTextField(
                    value = uiState.email,
                    onValueChange = viewModel::onEmailChanged,
                    labelText = "Email",
                    keyboardType = KeyboardType.Email
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Display current password field only if re-authentication is required
                if (uiState.isReAuthRequiredForEmail || uiState.isReAuthRequiredForPassword) {
                    Text(
                        text = "To save sensitive changes, please enter your current password.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    AuthTextField(
                        value = uiState.currentPassword,
                        onValueChange = viewModel::onCurrentPasswordChanged,
                        labelText = "Current Password",
                        keyboardType = KeyboardType.Password,
                        isPassword = true
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                Text("Change Password (Optional)", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))

                AuthTextField(
                    value = uiState.newPassword,
                    onValueChange = viewModel::onNewPasswordChanged,
                    labelText = "New Password",
                    keyboardType = KeyboardType.Password,
                    isPassword = true
                )
                Spacer(modifier = Modifier.height(16.dp))

                AuthTextField(
                    value = uiState.confirmPassword,
                    onValueChange = viewModel::onConfirmPasswordChanged,
                    labelText = "Confirm New Password",
                    keyboardType = KeyboardType.Password,
                    isPassword = true
                )
                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = viewModel::onSaveChanges,
                    enabled = !uiState.isSaving,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (uiState.isSaving) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                    } else if (uiState.isReAuthRequiredForEmail || uiState.isReAuthRequiredForPassword) {
                        Text("Re-authenticate & Save")
                    } else {
                        Text("Save Changes")
                    }
                }
            }
        }
    }
}
