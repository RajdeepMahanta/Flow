package com.rajdeep.flow.domain.usecase.user

import com.google.firebase.auth.FirebaseUser
import com.rajdeep.flow.domain.repository.UserRepository
import javax.inject.Inject

class UpdateUserProfileUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend fun updateUsername(userId: String, newUsername: String): Boolean {
        // Here you'll call a method on userRepository to update the username
        // For example: return userRepository.updateUsername(userId, newUsername)
        // This method needs to be defined in UserRepository and its implementation
        // For now, let's assume it returns a boolean for success
        return userRepository.updateUsername(userId, newUsername) // Placeholder
    }

    suspend fun updateAvatar(userId: String, avatarUrl: String?): Boolean {
        // Similar to updateUsername, this will call a method on userRepository
        // For example: return userRepository.updateAvatarUrl(userId, avatarUrl)
        // This method also needs to be defined in UserRepository
        return userRepository.updateAvatarUrl(userId, avatarUrl) // Placeholder
    }

    suspend fun updateStatus(userId: String, status: String): Boolean {
        // Update user status in the repository
        return userRepository.updateStatus(userId, status)
    }

    /**
     * Creates a user profile if it doesn't already exist.
     * This handles cases where profile creation failed during registration.
     *
     * @param firebaseUser The Firebase user to create a profile for
     * @param username The username to assign to the user
     * @return True if the user was created or already exists, false if creation failed
     */
    suspend fun createUserIfNotExists(firebaseUser: FirebaseUser, username: String): Boolean {
        return userRepository.createUser(firebaseUser, username)
    }
}