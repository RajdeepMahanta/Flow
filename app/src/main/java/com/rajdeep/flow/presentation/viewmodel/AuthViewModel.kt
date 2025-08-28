package com.rajdeep.flow.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rajdeep.flow.data.remote.firebase.auth.AuthResult
import com.rajdeep.flow.domain.usecase.auth.GetCurrentUserUseCase
import com.rajdeep.flow.domain.usecase.auth.LoginUseCase
import com.rajdeep.flow.domain.usecase.auth.LogoutUseCase
import com.rajdeep.flow.domain.usecase.auth.RegisterUseCase
import com.rajdeep.flow.domain.usecase.user.UpdateUserStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for handling all authentication-related logic and state.
 *
 * @HiltViewModel annotation marks this class for injection by Hilt. Hilt will automatically
 * provide the dependencies specified in the constructor.
 *
 * @Inject constructor injects the authentication use cases that this ViewModel needs.
 */
@HiltViewModel
class AuthViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val registerUseCase: RegisterUseCase,
    private val logoutUseCase: LogoutUseCase,
    val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val updateUserStatusUseCase: UpdateUserStatusUseCase
) : ViewModel() {

    // Backing property for the UI state to make it private
    private val _authState = MutableStateFlow<AuthScreenState>(AuthScreenState.Idle)
    // Publicly exposed StateFlow for the UI to observe
    val authState = _authState.asStateFlow()

    init {
        // Observe the current user's authentication state when the ViewModel is created.
        getCurrentUserUseCase().onEach { firebaseUser ->
            if (firebaseUser != null) {
                // If user is logged in, you might want to update the state or navigate
                _authState.value = AuthScreenState.Authenticated
            } else {
                // If user is logged out
                _authState.value = AuthScreenState.Unauthenticated
            }
        }.launchIn(viewModelScope)
    }

    /**
     * Handles the login event from the UI.
     * @param email The user's email.
     * @param password The user's password.
     */
    fun onLogin(email: String, password: String) {
        loginUseCase(email, password).onEach { result ->
            _authState.value = when (result) {
                is AuthResult.Success -> {
                    // Set user status to online after successful login
                    viewModelScope.launch {
                        updateUserStatusUseCase(result.user.uid, "Online")
                    }
                    AuthScreenState.Authenticated
                }
                is AuthResult.Error -> AuthScreenState.Error(result.message)
                is AuthResult.Loading -> AuthScreenState.Loading
            }
        }.launchIn(viewModelScope)
    }

    /**
     * Handles the registration event from the UI.
     * @param username The user's chosen username.
     * @param email The user's email.
     * @param password The user's password.
     */
    fun onRegister(username: String, email: String, password: String) { // Added username parameter
        registerUseCase(username, email, password).onEach { result -> // Pass username to use case
            _authState.value = when (result) {
                is AuthResult.Success -> {
                    // Set user status to online after successful registration
                    viewModelScope.launch {
                        updateUserStatusUseCase(result.user.uid, "Online")
                    }
                    AuthScreenState.Authenticated
                }
                is AuthResult.Error -> AuthScreenState.Error(result.message)
                is AuthResult.Loading -> AuthScreenState.Loading
            }
        }.launchIn(viewModelScope)
    }

    /**
     * Handles the logout event.
     */
    fun onLogout() {
        viewModelScope.launch {
            logoutUseCase() // Assuming logoutUseCase is a suspend function
            // The authState will be updated by the init block's observer of getCurrentUserUseCase
            // or you can explicitly set it here if logoutUseCase doesn't trigger that immediately.
            // For now, let's rely on the existing init block's observation.
            // _authState.value = AuthScreenState.Unauthenticated // Optionally set immediately
        }
    }

    /**
     * Emits an error state when passwords do not match during registration.
     */
    fun emitPasswordMismatchError() {
        _authState.value = AuthScreenState.Error("Passwords do not match.")
    }

    /**
     * Resets the auth state back to Idle, for example, after an error has been shown.
     */
    fun resetState() {
        _authState.value = AuthScreenState.Idle
    }
}

/**
 * A sealed interface to represent the different states of the authentication UI.
 * This is more scalable than a sealed class if you want different screens to share some states.
 */
sealed interface AuthScreenState {
    object Idle : AuthScreenState
    object Loading : AuthScreenState
    object Authenticated : AuthScreenState
    object Unauthenticated : AuthScreenState
    data class Error(val message: String) : AuthScreenState
}
