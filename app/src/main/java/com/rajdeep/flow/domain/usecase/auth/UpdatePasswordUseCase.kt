package com.rajdeep.flow.domain.usecase.auth

import com.rajdeep.flow.data.remote.firebase.auth.AuthRepository
import com.rajdeep.flow.utils.Resource // Added import
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import javax.inject.Inject

class UpdatePasswordUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(newPassword: String): Result<Unit> {
        if (newPassword.isBlank() || newPassword.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters long."))
        }

        // Convert Resource to Result
        return when (val resource = authRepository.updateUserPassword(newPassword)) {
            is Resource.Success -> Result.success(Unit)
            is Resource.Error -> {
                // If Resource.Error has an 'exception' property:
                Result.failure(resource.exception ?: RuntimeException(resource.message ?: "Unknown error updating password"))
                // If Resource.Error only has a 'message' property and no 'exception':
                // Result.failure(RuntimeException(resource.message ?: "Unknown error updating password"))
            }
            is Resource.Loading -> {
                // This state might not be directly returned from a suspend function like this,
                // but if it could, you'd need to decide how to map it.
                // For now, let's treat it as an unexpected state for a direct Result conversion.
                Result.failure(IllegalStateException("Password update returned unexpected Loading state for Result conversion"))
            }
            // Add other sealed subtypes of Resource if they exist and need handling
        }
    }
}