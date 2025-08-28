package com.rajdeep.flow.domain.usecase.user

import com.rajdeep.flow.domain.repository.UserRepository
import javax.inject.Inject

/**
 * Use case for updating a user's status (online, offline, busy, etc.).
 * This encapsulates the business logic for status updates.
 */
class UpdateUserStatusUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    /**
     * Updates the user's status in the database.
     *
     * @param userId The ID of the user whose status to update
     * @param status The new status (e.g., "Online", "Offline", "Busy", "Away")
     * @return Boolean indicating if the update was successful
     */
    suspend operator fun invoke(userId: String, status: String): Boolean {
        return userRepository.updateStatus(userId, status)
    }
}
