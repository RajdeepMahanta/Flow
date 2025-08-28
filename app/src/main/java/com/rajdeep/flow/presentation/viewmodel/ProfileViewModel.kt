package com.rajdeep.flow.presentation.viewmodel

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.rajdeep.flow.data.remote.firebase.storage.UploadResult
import com.rajdeep.flow.domain.model.User
import com.rajdeep.flow.domain.usecase.auth.GetCurrentUserUseCase
import com.rajdeep.flow.domain.usecase.auth.ReauthenticateUserUseCase
import com.rajdeep.flow.domain.usecase.auth.UpdateEmailUseCase
import com.rajdeep.flow.domain.usecase.auth.UpdatePasswordUseCase
import com.rajdeep.flow.domain.usecase.media.UploadFileUseCase
import com.rajdeep.flow.domain.usecase.user.GetUserUseCase
import com.rajdeep.flow.domain.usecase.user.UpdateUserProfileUseCase
import com.rajdeep.flow.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlinx.coroutines.flow.collect // Keep this for other collects

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val getUserUseCase: GetUserUseCase,
    private val updateUserProfileUseCase: UpdateUserProfileUseCase,
    private val uploadFileUseCase: UploadFileUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase, // For user ID
    private val updateEmailUseCase: UpdateEmailUseCase,
    private val updatePasswordUseCase: UpdatePasswordUseCase,
    private val reauthenticateUserUseCase: ReauthenticateUserUseCase
) : ViewModel() {

    private val TAG = "ProfileViewModel"

    private val _uiState = MutableStateFlow(EditProfileUiState())
    val uiState = _uiState.asStateFlow()

    private val _eventFlow = MutableSharedFlow<EditProfileEvent>()
    val eventFlow = _eventFlow.asSharedFlow()

    private var pendingNewEmail: String? = null
    private var pendingNewPassword: String? = null

    private lateinit var currentUserId: String
    private var originalEmail: String? = null
    private var originalUsername: String? = null

    init {
        loadCurrentUser()
    }

    private fun loadCurrentUser() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingUser = true) }
            getCurrentUserUseCase().collect { firebaseUser ->
                if (firebaseUser != null) {
                    currentUserId = firebaseUser.uid
                    originalEmail = firebaseUser.email
                    _uiState.update { it.copy(email = firebaseUser.email ?: "") }
                    loadUserProfile(firebaseUser.uid)
                } else {
                    _uiState.update { it.copy(isLoadingUser = false) }
                    _eventFlow.emit(EditProfileEvent.Error("User not authenticated."))
                }
            }
        }
    }

    fun loadUserProfile(userId: String) {
        viewModelScope.launch {
            getUserUseCase(userId).collect { user ->
                if (user != null) {
                    originalUsername = user.username
                    _uiState.update {
                        it.copy(
                            isLoadingUser = false,
                            username = user.username,
                            avatarUrl = user.avatarUrl,
                            status = user.status, // Add this line to sync the status
                            user = user
                        )
                    }
                } else {
                    // User profile doesn't exist - attempt to create a default one
                    Log.w(TAG, "User profile not found for userId: $userId. Attempting to create default profile.")
                    createDefaultUserProfile(userId)
                }
            }
        }
    }

    /**
     * Creates a default user profile for users who don't have one.
     * This handles cases where the profile creation failed during registration.
     */
    private fun createDefaultUserProfile(userId: String) {
        viewModelScope.launch {
            try {
                // Get the current Firebase user to extract email
                getCurrentUserUseCase().collect { firebaseUser ->
                    if (firebaseUser != null && firebaseUser.uid == userId) {
                        val email = firebaseUser.email ?: ""
                        val defaultUsername = email.substringBefore("@").ifEmpty { "User$userId" }

                        Log.d(TAG, "Creating default profile for user: $userId with username: $defaultUsername")

                        // Attempt to create the user profile
                        val success = updateUserProfileUseCase.createUserIfNotExists(firebaseUser, defaultUsername)

                        if (success) {
                            Log.i(TAG, "Successfully created default profile for user: $userId")
                            // Reload the profile now that it exists
                            loadUserProfile(userId)
                        } else {
                            Log.e(TAG, "Failed to create default profile for user: $userId")
                            _uiState.update { it.copy(isLoadingUser = false) }
                            _eventFlow.emit(EditProfileEvent.Error("Failed to create user profile. Please try logging out and back in."))
                        }
                    } else {
                        _uiState.update { it.copy(isLoadingUser = false) }
                        _eventFlow.emit(EditProfileEvent.Error("User authentication mismatch."))
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error creating default user profile: ${e.message}", e)
                _uiState.update { it.copy(isLoadingUser = false) }
                _eventFlow.emit(EditProfileEvent.Error("Failed to load user profile."))
            }
        }
    }

    fun onUsernameChanged(username: String) {
        _uiState.update { it.copy(username = username) }
    }

    fun onEmailChanged(email: String) {
        _uiState.update { it.copy(email = email) }
    }

    fun onCurrentPasswordChanged(password: String) {
        _uiState.update { it.copy(currentPassword = password) }
    }

    fun onNewPasswordChanged(password: String) {
        _uiState.update { it.copy(newPassword = password) }
    }

    fun onConfirmPasswordChanged(password: String) {
        _uiState.update { it.copy(confirmPassword = password) }
    }

    fun onAvatarUriChanged(uri: Uri?) {
        _uiState.update { it.copy(selectedImageUri = uri) }
    }

    fun onRemoveAvatar() {
        _uiState.update {
            it.copy(
                selectedImageUri = null,
                avatarUrl = null
            )
        }
    }

    fun onStatusChanged(status: String) {
        _uiState.update { it.copy(status = status) }
        // Update status immediately without waiting for save
        updateUserStatus(status)
    }

    private fun updateUserStatus(status: String) {
        viewModelScope.launch {
            android.util.Log.d(TAG, "Updating user status to: $status")
            try {
                val success = updateUserProfileUseCase.updateStatus(currentUserId, status)
                if (success) {
                    // Update the user object in the state
                    _uiState.update { currentState ->
                        currentState.copy(
                            user = currentState.user?.copy(status = status)
                        )
                    }
                    android.util.Log.d(TAG, "User status updated successfully")
                } else {
                    android.util.Log.e(TAG, "Failed to update user status")
                    _eventFlow.emit(EditProfileEvent.Error("Failed to update status"))
                }
            } catch (e: Exception) {
                android.util.Log.e(TAG, "Error updating user status: ${e.message}")
                _eventFlow.emit(EditProfileEvent.Error("Error updating status: ${e.localizedMessage}"))
            }
        }
    }

    fun onSaveChanges() {
        viewModelScope.launch {
            val currentState = _uiState.value
            if (currentState.isSaving) return@launch

            _uiState.update { it.copy(isSaving = true, isReAuthRequiredForEmail = false, isReAuthRequiredForPassword = false) }

            var overallSuccess = true
            var errorMessage: String? = null

            // --- Re-authentication Check and Execution (if needed from previous attempt) ---
            if (currentState.isReAuthRequiredForEmail || currentState.isReAuthRequiredForPassword) {
                if (currentState.currentPassword.isBlank()) {
                    _eventFlow.emit(EditProfileEvent.Error("Current password is required to save changes."))
                    _uiState.update { it.copy(isSaving = false) }
                    return@launch
                }
                Log.d(TAG, "Re-authentication needed. Attempting with provided password.")
                when (val reAuthResult = reauthenticateUserUseCase(currentState.currentPassword)) {
                    is Resource.Success -> {
                        Log.d(TAG, "Re-authentication successful.")
                        _uiState.update { it.copy(currentPassword = "") } // Clear current password
                        _uiState.update { it.copy(isReAuthRequiredForEmail = false, isReAuthRequiredForPassword = false) }

                        // Retry pending email change
                        pendingNewEmail?.let {
                            Log.d(TAG, "Retrying email update to: $it after re-auth")
                            val emailUpdateResult = updateEmailUseCase(it)
                            if (emailUpdateResult is Resource.Error) {
                                overallSuccess = false
                                errorMessage = (errorMessage ?: "") + (emailUpdateResult.message ?: "Failed to update email. ")
                                handleAuthException(emailUpdateResult.exception, isRetrying = true)
                            } else {
                                originalEmail = it
                                _uiState.update { st -> st.copy(email = it) }
                            }
                            pendingNewEmail = null
                        }
                        // Retry pending password change
                        pendingNewPassword?.let {
                            Log.d(TAG, "Retrying password update after re-auth")
                            val passwordUpdateResult = updatePasswordUseCase(it)
                            if (passwordUpdateResult is Resource.Error) {
                                overallSuccess = false
                                errorMessage = (errorMessage ?: "") + (passwordUpdateResult.message ?: "Failed to update password. ")
                                handleAuthException(passwordUpdateResult.exception, isRetrying = true)
                            } else {
                                _uiState.update { st -> st.copy(newPassword = "", confirmPassword = "") }
                            }
                            pendingNewPassword = null
                        }
                    }
                    is Resource.Error -> {
                        Log.e(TAG, "Re-authentication failed: ${reAuthResult.message}")
                        _eventFlow.emit(EditProfileEvent.Error(reAuthResult.message ?: "Re-authentication failed."))
                        _uiState.update { it.copy(isSaving = false) } // Keep re-auth flags set if re-auth fails
                        return@launch
                    }
                    is Resource.Loading -> { /* Handled by UI state */ }
                }
            }

            // Proceed with other updates only if no re-auth is currently flagged as required OR re-auth just succeeded
            if (overallSuccess && !(_uiState.value.isReAuthRequiredForEmail || _uiState.value.isReAuthRequiredForPassword)) {
                // --- Avatar Update (upload new image OR remove existing avatar) ---
                when {
                    // Case 1: New image selected - upload it
                    currentState.selectedImageUri != null -> {
                        Log.d(TAG, "Avatar changed, attempting to upload.")
                        var avatarUploadedAndSaved = false
                        uploadFileUseCase(currentState.selectedImageUri, "avatars/$currentUserId/avatar.jpg").collect { result ->
                            when (result) {
                                is UploadResult.Success -> {
                                    Log.d(TAG, "Avatar uploaded: ${result.downloadUrl}")
                                    val avatarDbUpdateSuccess = updateUserProfileUseCase.updateAvatar(currentUserId, result.downloadUrl)
                                    if (!avatarDbUpdateSuccess) {
                                        overallSuccess = false
                                        errorMessage = (errorMessage ?: "") + "Failed to update avatar URL in profile. "
                                        Log.e(TAG, "Failed to update avatar URL in profile.")
                                    } else {
                                        _uiState.update { currentState ->
                                            currentState.copy(
                                                avatarUrl = result.downloadUrl,
                                                user = currentState.user?.copy(avatarUrl = result.downloadUrl),
                                                selectedImageUri = null
                                            )
                                        }
                                        avatarUploadedAndSaved = true
                                    }
                                }
                                is UploadResult.Failure -> {
                                    overallSuccess = false
                                    errorMessage = (errorMessage ?: "") + (result.exception.message ?: "Failed to upload avatar. ")
                                    Log.e(TAG, "Failed to upload avatar: ${result.exception.message}")
                                }
                                is UploadResult.Loading -> Log.d(TAG, "Avatar uploading...")
                                is UploadResult.Progress -> Log.d(TAG, "Avatar upload progress: ${result.percentage}%")
                            }
                        }
                        if (!avatarUploadedAndSaved && overallSuccess) {
                            overallSuccess = false
                            errorMessage = (errorMessage ?: "") + "Avatar upload did not complete. "
                            Log.e(TAG, "Avatar upload flow completed without success/error for selected URI.")
                        }
                    }

                    // Case 2: Avatar removed (both selectedImageUri and avatarUrl are null, but user had an avatar before)
                    currentState.selectedImageUri == null && currentState.avatarUrl == null && currentState.user?.avatarUrl != null -> {
                        Log.d(TAG, "Avatar removed, updating profile to remove avatar URL.")
                        val avatarRemovalSuccess = updateUserProfileUseCase.updateAvatar(currentUserId, null)
                        if (!avatarRemovalSuccess) {
                            overallSuccess = false
                            errorMessage = (errorMessage ?: "") + "Failed to remove avatar from profile. "
                            Log.e(TAG, "Failed to remove avatar from profile.")
                        } else {
                            _uiState.update { currentState ->
                                currentState.copy(
                                    avatarUrl = null,
                                    user = currentState.user?.copy(avatarUrl = null)
                                )
                            }
                            Log.d(TAG, "Avatar successfully removed from profile.")
                        }
                    }

                    // Case 3: No avatar changes - do nothing
                    else -> {
                        Log.d(TAG, "No avatar changes detected.")
                    }
                }

                // --- Username Update (if changed) ---
                if (currentState.username.isNotBlank() && currentState.username != originalUsername) {
                    Log.d(TAG, "Username changed to: ${currentState.username}. Original: $originalUsername")
                    if (!updateUserProfileUseCase.updateUsername(currentUserId, currentState.username)) {
                        overallSuccess = false
                        errorMessage = (errorMessage ?: "") + "Failed to update username. "
                    } else {
                        originalUsername = currentState.username // Update original on success
                    }
                }

                // --- Email Update (if changed and no re-auth required *now*) ---
                if (currentState.email.isNotBlank() && currentState.email != originalEmail && pendingNewEmail == null) {
                    Log.d(TAG, "Email changed to: ${currentState.email}. Original: $originalEmail. Attempting update.")
                    pendingNewEmail = currentState.email
                    val emailResult = updateEmailUseCase(currentState.email)
                    if (emailResult is Resource.Error) {
                        overallSuccess = false
                        errorMessage = (errorMessage ?: "") + (emailResult.message ?: "Failed to update email. ")
                        handleAuthException(emailResult.exception)
                    } else {
                        originalEmail = currentState.email // Update original on success
                        pendingNewEmail = null
                    }
                }

                // --- Password Update (if new password provided and no re-auth required *now*) ---
                if (currentState.newPassword.isNotBlank() && pendingNewPassword == null) {
                    if (currentState.newPassword != currentState.confirmPassword) {
                        overallSuccess = false
                        errorMessage = (errorMessage ?: "") + "New passwords do not match. "
                    } else {
                        Log.d(TAG, "New password provided. Attempting update.")
                        pendingNewPassword = currentState.newPassword
                        val passwordResult = updatePasswordUseCase(currentState.newPassword)
                        if (passwordResult is Resource.Error) {
                            overallSuccess = false
                            errorMessage = (errorMessage ?: "") + (passwordResult.message ?: "Failed to update password. ")
                            handleAuthException(passwordResult.exception)
                        } else {
                            _uiState.update { it.copy(newPassword = "", confirmPassword = "") } // Clear passwords on success
                            pendingNewPassword = null
                        }
                    }
                }
            }

            _uiState.update { it.copy(isSaving = false) }

            if (!overallSuccess && (pendingNewEmail != null || pendingNewPassword != null) && !(_uiState.value.isReAuthRequiredForEmail || _uiState.value.isReAuthRequiredForPassword) ) {
                 // If an operation failed but didn't set reauth, it's a general error.
                 // Re-auth required gets handled by the specific isReAuthRequired flags.
            } else if (_uiState.value.isReAuthRequiredForEmail || _uiState.value.isReAuthRequiredForPassword) {
                 // Message already emitted by handleAuthException or will be shown by UI state
                 Log.d(TAG, "Save process concluded, re-authentication is still required.")
            } else if (overallSuccess && errorMessage == null) {
                _eventFlow.emit(EditProfileEvent.SaveChangesSuccess)
                Log.d(TAG, "Save changes successful.")
            }

            errorMessage?.let { _eventFlow.emit(EditProfileEvent.Error(it.trim())) }
        }
    }

    private suspend fun handleAuthException(exception: Exception?, isRetrying: Boolean = false) {
        if (exception is FirebaseAuthRecentLoginRequiredException) {
            var reAuthMessage = "Changing sensitive data requires re-authentication. Please enter your current password."
            var emailReAuthNeeded = false
            var passwordReAuthNeeded = false

            if (pendingNewEmail != null && !_uiState.value.isReAuthRequiredForEmail) {
                emailReAuthNeeded = true
                Log.d(TAG, "Re-auth required for email change.")
            }
            if (pendingNewPassword != null && !_uiState.value.isReAuthRequiredForPassword) {
                passwordReAuthNeeded = true
                Log.d(TAG, "Re-auth required for password change.")
            }

            if(emailReAuthNeeded || passwordReAuthNeeded){
                 _uiState.update { it.copy(isReAuthRequiredForEmail = emailReAuthNeeded, isReAuthRequiredForPassword = passwordReAuthNeeded) }
                 if(!isRetrying) { // Only emit event if it's the first time, not during a retry after re-auth attempt
                    _eventFlow.emit(EditProfileEvent.ReAuthenticationRequired(reAuthMessage))
                 }
            }
        }
    }
}

data class EditProfileUiState(
    val isLoadingUser: Boolean = true,
    val user: User? = null,
    val username: String = "",
    val email: String = "",
    val currentPassword: String = "", // For re-authentication
    val newPassword: String = "",
    val confirmPassword: String = "",
    val avatarUrl: String? = null,
    val selectedImageUri: Uri? = null,
    val status: String = "Online", // Add status field
    val isSaving: Boolean = false,
    val isReAuthRequiredForEmail: Boolean = false,
    val isReAuthRequiredForPassword: Boolean = false
)

sealed interface EditProfileEvent {
    object SaveChangesSuccess : EditProfileEvent
    data class Error(val message: String) : EditProfileEvent
    data class ReAuthenticationRequired(val message: String) : EditProfileEvent
}
