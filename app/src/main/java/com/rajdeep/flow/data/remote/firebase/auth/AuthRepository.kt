package com.rajdeep.flow.data.remote.firebase.auth

import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseUser
import com.rajdeep.flow.utils.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * A repository that handles authentication operations by interacting with FirebaseAuthManager.
 * It translates raw Firebase results or exceptions into the structured AuthResult sealed class.
 *
 * @Inject constructor tells Hilt how to create an instance of this class.
 * @Singleton ensures that there is only one instance for the entire application lifecycle.
 */
@Singleton
class AuthRepository @Inject constructor(
    private val authManager: FirebaseAuthManager
) {

    /**
     * Provides a real-time flow of the current authentication state, mapped to FirebaseUser.
     */
    val user: Flow<FirebaseUser?> = authManager.authState

    /**
     * Registers a new user with email and password.
     * @param email The user\'s email.
     * @param password The user\'s password.
     * @return A Flow that emits AuthResult states: Loading, then Success or Error.
     */
    fun registerWithEmailPassword(email: String, password: String): Flow<AuthResult> = flow {
        emit(AuthResult.Loading)
        try {
            val user = authManager.registerWithEmailPassword(email, password)
            if (user != null) {
                emit(AuthResult.Success(user))
            } else {
                emit(AuthResult.Error("Registration failed: Unknown error."))
            }
        } catch (e: Exception) {
            emit(AuthResult.Error(e.message ?: "An unexpected error occurred."))
        }
    }

    /**
     * Signs in a user with email and password.
     * @param email The user\'s email.
     * @param password The user\'s password.
     * @return A Flow that emits AuthResult states: Loading, then Success or Error.
     */
    fun signInWithEmailPassword(email: String, password: String): Flow<AuthResult> = flow {
        emit(AuthResult.Loading)
        try {
            val user = authManager.signInWithEmailPassword(email, password)
            if (user != null) {
                emit(AuthResult.Success(user))
            } else {
                emit(AuthResult.Error("Login failed: Unknown error."))
            }
        } catch (e: Exception) {
            emit(AuthResult.Error(e.message ?: "An unexpected error occurred."))
        }
    }

    /**
     * Signs in a user with a third-party credential (e.g., Google).
     * @param credential The credential from the provider.
     * @return A Flow that emits AuthResult states.
     */
    fun signInWithCredential(credential: AuthCredential): Flow<AuthResult> = flow {
        emit(AuthResult.Loading)
        try {
            val user = authManager.signInWithCredential(credential)
            if (user != null) {
                emit(AuthResult.Success(user))
            } else {
                emit(AuthResult.Error("Sign in failed: Unknown error."))
            }
        } catch (e: Exception) {
            emit(AuthResult.Error(e.message ?: "An unexpected error occurred."))
        }
    }

    /**
     * Signs out the current user.
     */
    fun signOut() {
        authManager.signOut()
    }

    /**
     * Updates the current user\'s password.
     * @param newPassword The new password.
     * @return A Result indicating success or failure. Catches FirebaseAuthRecentLoginRequiredException specifically.
     */
    suspend fun updateUserPassword(newPassword: String): Resource<Unit> {
        return try {
            val firebaseUser = authManager.getCurrentUser() 
            if (firebaseUser != null) {
                firebaseUser.updatePassword(newPassword).await()
                Resource.Success(Unit)
            } else {
                Resource.Error("User not authenticated.")
            }
        } catch (e: FirebaseAuthRecentLoginRequiredException) {
            Resource.Error("Recent login required to update password.", e) 
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to update password.", e)
        }
    }

    /**
     * Updates the current user\'s email address.
     * @param newEmail The new email address.
     * @return A Resource indicating success or failure.
     */
    suspend fun updateUserEmail(newEmail: String): Resource<Unit> {
        return try {
            val firebaseUser = authManager.getCurrentUser()
            if (firebaseUser != null) {
                firebaseUser.updateEmail(newEmail).await()
                Resource.Success(Unit)
            } else {
                Resource.Error("User not authenticated.")
            }
        } catch (e: FirebaseAuthRecentLoginRequiredException) {
            Resource.Error("Recent login required to update email.", e)
        } catch (e: FirebaseAuthUserCollisionException) {
            Resource.Error("Email already in use by another account.", e)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to update email.", e)
        }
    }

    /**
     * Re-authenticates the current user with their password.
     * @param password The user\'s current password.
     * @return A Resource indicating success or failure.
     */
    suspend fun reauthenticateUser(password: String): Resource<Unit> {
        return try {
            val firebaseUser = authManager.getCurrentUser()
            if (firebaseUser != null && firebaseUser.email != null) {
                val credential = EmailAuthProvider.getCredential(firebaseUser.email!!, password)
                firebaseUser.reauthenticate(credential).await()
                Resource.Success(Unit)
            } else {
                Resource.Error("User not authenticated or email not found.")
            }
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            Resource.Error("Invalid password.", e)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Re-authentication failed.", e)
        }
    }
}
