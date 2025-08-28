package com.rajdeep.flow.domain.usecase.auth

import com.rajdeep.flow.data.remote.firebase.auth.AuthRepository
import com.rajdeep.flow.utils.Resource
import javax.inject.Inject

class ReauthenticateUserUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(password: String): Resource<Unit> {
        if (password.isBlank()) {
            return Resource.Error("Password cannot be empty.")
        }
        return authRepository.reauthenticateUser(password)
    }
}
