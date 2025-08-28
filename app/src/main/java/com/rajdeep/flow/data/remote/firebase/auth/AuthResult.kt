package com.rajdeep.flow.data.remote.firebase.auth

import com.google.firebase.auth.FirebaseUser

/**
 * A sealed class representing the result of an authentication operation.
 *
 * Using a sealed class is ideal for representing state because it allows you to define a
 * closed set of possible outcomes. The compiler knows all possible subclasses, which makes
 * `when` expressions exhaustive without needing an `else` branch, preventing bugs.
 */
sealed class AuthResult {
    /**
     * Represents a successful authentication.
     * @param user The FirebaseUser object returned upon successful login or registration.
     */
    data class Success(val user: FirebaseUser) : AuthResult()

    /**
     * Represents a failed authentication.
     * @param message A descriptive error message explaining the failure.
     */
    data class Error(val message: String) : AuthResult()

    /**
     * Represents an authentication operation that is currently in progress.
     * This is useful for showing loading indicators in the UI.
     */
    object Loading : AuthResult()
}
