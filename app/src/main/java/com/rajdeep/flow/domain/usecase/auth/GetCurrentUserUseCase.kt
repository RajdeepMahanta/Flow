package com.rajdeep.flow.domain.usecase.auth

import com.google.firebase.auth.FirebaseUser
import com.rajdeep.flow.data.remote.firebase.auth.AuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCurrentUserUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {

    // This is the function that actually performs the logic
    fun execute(): Flow<FirebaseUser?> {
        // Return the user Flow directly from the repository
        return authRepository.user
    }

    // Add the invoke operator function
    operator fun invoke(): Flow<FirebaseUser?> {
        return execute()
    }
}