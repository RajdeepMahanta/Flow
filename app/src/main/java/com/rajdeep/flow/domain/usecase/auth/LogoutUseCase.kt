package com.rajdeep.flow.domain.usecase.auth

import com.rajdeep.flow.data.remote.firebase.auth.AuthRepository
import com.rajdeep.flow.domain.usecase.user.UpdateUserStatusUseCase
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject

/**
 * A use case for handling user logout.
 *
 * This class's only responsibility is to sign out the current user. It's a good practice
 * to encapsulate this logic in a use case, even if it's a simple delegation, as it
 * keeps the ViewModel clean and the business logic centralized.
 */
class LogoutUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val updateUserStatusUseCase: UpdateUserStatusUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase
) {

    /**
     * Executes the logout business logic.
     * Sets user status to offline before signing out.
     */
    suspend operator fun invoke() {
        try {
            // Get current user before signing out
            val currentUser = getCurrentUserUseCase().firstOrNull()

            // Set user status to offline in Firebase before logout
            currentUser?.let { user ->
                android.util.Log.d("LogoutUseCase", "Setting user ${user.uid} to offline before logout")
                val statusUpdated = updateUserStatusUseCase(user.uid, "Offline")
                if (statusUpdated) {
                    android.util.Log.d("LogoutUseCase", "Successfully set user ${user.uid} to offline")
                } else {
                    android.util.Log.w("LogoutUseCase", "Failed to set user ${user.uid} to offline")
                }
            }

            // Sign out the user
            authRepository.signOut()
            android.util.Log.d("LogoutUseCase", "User signed out successfully")

        } catch (e: Exception) {
            android.util.Log.e("LogoutUseCase", "Error during logout: ${e.message}", e)
            // Still sign out even if status update fails
            authRepository.signOut()
        }
    }
}
