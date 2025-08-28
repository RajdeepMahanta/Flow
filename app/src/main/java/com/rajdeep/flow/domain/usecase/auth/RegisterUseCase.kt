package com.rajdeep.flow.domain.usecase.auth

import com.rajdeep.flow.data.remote.firebase.auth.AuthRepository
import com.rajdeep.flow.data.remote.firebase.auth.AuthResult
import com.rajdeep.flow.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 * A use case for handling new user registration.
 *
 * This class encapsulates the business logic for registering a user, which involves two steps:
 * 1. Creating the user in Firebase Authentication.
 * 2. Creating a corresponding user profile document in Firestore.
 * This orchestration is the primary responsibility of the use case.
 */
class RegisterUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) {

    /**
     * Executes the registration business logic.
     *
     * @param username The user's chosen username.
     * @param email The user's email address.
     * @param password The user's password.
     * @return A Flow that emits the state of the authentication attempt (Loading, Success, or Error).
     */
    operator fun invoke(username: String, email: String, password: String): Flow<AuthResult> { // Added username parameter
        // Basic validation before proceeding
        if (username.isBlank()) { // Added username validation
            return flow { emit(AuthResult.Error("Username cannot be empty.")) }
        }
        if (email.isBlank() || password.isBlank()) {
            return flow { emit(AuthResult.Error("Email and password cannot be empty.")) }
        }
        if (password.length < 6) {
            return flow { emit(AuthResult.Error("Password must be at least 6 characters long.")) }
        }

        // Start the registration flow
        return authRepository.registerWithEmailPassword(email, password).flatMapConcat { authResult ->
            when (authResult) {
                is AuthResult.Success -> {
                    // If auth is successful, create the user profile in Firestore
                    // Pass username to createUser method
                    val profileCreated = userRepository.createUser(authResult.user, username)
                    if (profileCreated) {
                        // If profile creation is also successful, emit the final success state
                        flow { emit(authResult) }
                    } else {
                        // If profile creation fails, emit an error.
                        // In a real app, you might want to delete the auth user here to clean up.
                        flow { emit(AuthResult.Error("Could not create user profile.")) }
                    }
                }
                // For Loading and Error states, just pass them through
                else -> flow { emit(authResult) }
            }
        }
    }
}
