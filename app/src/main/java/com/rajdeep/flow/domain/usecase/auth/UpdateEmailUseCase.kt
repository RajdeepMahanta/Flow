package com.rajdeep.flow.domain.usecase.auth

import com.rajdeep.flow.data.remote.firebase.auth.AuthRepository
import com.rajdeep.flow.utils.Resource
import javax.inject.Inject

class UpdateEmailUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(newEmail: String): Resource<Unit> {
        if (newEmail.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(newEmail).matches()) {
            return Resource.Error("Invalid email address.")
        }
        return authRepository.updateUserEmail(newEmail)
    }
}
