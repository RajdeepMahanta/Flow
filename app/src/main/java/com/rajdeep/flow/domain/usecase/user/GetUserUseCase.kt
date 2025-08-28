package com.rajdeep.flow.domain.usecase.user

import com.rajdeep.flow.domain.model.User
import com.rajdeep.flow.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case for getting user information by user ID.
 * This is useful for fetching server owners or other user details.
 */
class GetUserUseCase @Inject constructor(
    private val userRepository: UserRepository
) {

    /**
     * Gets a user by their ID from Firebase/local cache.
     * @param userId The ID of the user to fetch
     * @return A Flow that emits the User object or null if not found
     */
    operator fun invoke(userId: String): Flow<User?> {
        return userRepository.getUser(userId)
    }
}
