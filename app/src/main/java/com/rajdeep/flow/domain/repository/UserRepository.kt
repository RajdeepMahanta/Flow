package com.rajdeep.flow.domain.repository

import com.google.firebase.auth.FirebaseUser
import com.rajdeep.flow.domain.model.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {

    fun getUser(userId: String): Flow<User?>

    suspend fun fetchAndCacheRemoteUser(userId: String): User? // New function

    // Updated createUser to include username
    suspend fun createUser(firebaseUser: FirebaseUser, username: String): Boolean

    // New methods to be added:
    suspend fun updateUsername(userId: String, newUsername: String): Boolean

    suspend fun updateAvatarUrl(userId: String, avatarUrl: String?): Boolean

    suspend fun updateStatus(userId: String, status: String): Boolean

    /**
     * Retrieves the ID of the currently authenticated user.
     *
     * @return The current user's ID (UID) if logged in, otherwise null.
     */
    fun getCurrentUserId(): String?
}
