package com.rajdeep.flow.data.repository

import android.util.Log
import com.google.firebase.auth.FirebaseAuth // Added FirebaseAuth import
import com.google.firebase.auth.FirebaseUser
import com.rajdeep.flow.data.local.dao.UserDao
import com.rajdeep.flow.data.local.entities.UserEntity
import com.rajdeep.flow.data.remote.dto.UserDto // Assuming UserDto is in this package
import com.rajdeep.flow.data.remote.firebase.firestore.UserFirestoreRepository
import com.rajdeep.flow.domain.model.User
import com.rajdeep.flow.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val userDao: UserDao,
    private val userFirestoreRepository: UserFirestoreRepository,
    private val firebaseAuth: FirebaseAuth // Added FirebaseAuth to constructor
) : UserRepository {

    private val TAG = "UserRepositoryImpl"

    override fun getUser(userId: String): Flow<User?> {
        Log.d(TAG, "getUser called for userId: $userId")
        return userDao.getUserById(userId).map { entity ->
            val entityStatus = if (entity == null) "null" else "found"
            Log.d(TAG, "getUser - Local data for userId $userId: $entityStatus")
            entity?.toDomainModel()
        }
    }

    override suspend fun fetchAndCacheRemoteUser(userId: String): User? {
        Log.d(TAG, "fetchAndCacheRemoteUser called for userId: $userId")
        return try {
            val userDto = userFirestoreRepository.getUser(userId)
            if (userDto != null) {
                Log.d(TAG, "fetchAndCacheRemoteUser - Fetched DTO from Firestore for $userId: ${userDto.toString()}")
                userDao.upsertUser(userDto.toEntity()) // Cache in Room
                Log.d(TAG, "fetchAndCacheRemoteUser - Cached entity for $userId")
                userDto.toDomainModel() // Return domain model
            } else {
                Log.d(TAG, "fetchAndCacheRemoteUser - No DTO found in Firestore for $userId")
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "fetchAndCacheRemoteUser - Error fetching user $userId from Firestore: ${e.message}", e)
            null
        }
    }

    override suspend fun createUser(firebaseUser: FirebaseUser, username: String): Boolean {
        Log.d(TAG, "createUser called for userId: ${firebaseUser.uid}, username: $username")
        val success = userFirestoreRepository.createUser(firebaseUser, username)
        if (success) {
            Log.d(TAG, "createUser - Firestore creation successful for ${firebaseUser.uid}. Fetching and caching.")
            fetchAndCacheRemoteUser(firebaseUser.uid) // Fetch and cache after creation
        } else {
            Log.d(TAG, "createUser - Firestore creation failed for ${firebaseUser.uid}")
        }
        return success
    }

    override suspend fun updateUsername(userId: String, newUsername: String): Boolean {
        Log.d(TAG, "updateUsername called for userId: $userId, newUsername: $newUsername")
        val firestoreSuccess = userFirestoreRepository.updateUsername(userId, newUsername)
        if (firestoreSuccess) {
            Log.d(TAG, "updateUsername - Firestore update successful for $userId. Updating local cache.")
            // Update local cache
            val userEntity = userDao.getUserById(userId).firstOrNull()
            userEntity?.let {
                userDao.upsertUser(it.copy(username = newUsername))
                Log.d(TAG, "updateUsername - Updated local cache for $userId with new username.")
            } ?: run {
                Log.d(TAG, "updateUsername - User $userId not in local cache. Fetching and caching.")
                fetchAndCacheRemoteUser(userId)
            }
            return true
        }
        Log.d(TAG, "updateUsername - Firestore update failed for $userId.")
        return false
    }

    override suspend fun updateAvatarUrl(userId: String, avatarUrl: String?): Boolean {
        Log.d(TAG, "updateAvatarUrl called for userId: $userId, avatarUrl: $avatarUrl")
        val firestoreSuccess = userFirestoreRepository.updateAvatarUrl(userId, avatarUrl)
        if (firestoreSuccess) {
            Log.d(TAG, "updateAvatarUrl - Firestore update successful for $userId. Updating local cache.")
            // Update local cache
            val userEntity = userDao.getUserById(userId).firstOrNull()
            userEntity?.let {
                userDao.upsertUser(it.copy(avatarUrl = avatarUrl))
                Log.d(TAG, "updateAvatarUrl - Updated local cache for $userId with new avatar.")
            } ?: run {
                Log.d(TAG, "updateAvatarUrl - User $userId not in local cache. Fetching and caching.")
                fetchAndCacheRemoteUser(userId)
            }
            return true
        }
        Log.d(TAG, "updateAvatarUrl - Firestore update failed for $userId.")
        return false
    }

    override suspend fun updateStatus(userId: String, status: String): Boolean {
        Log.d(TAG, "updateStatus called for userId: $userId, status: $status")
        val firestoreSuccess = userFirestoreRepository.updateStatus(userId, status)
        if (firestoreSuccess) {
            Log.d(TAG, "updateStatus - Firestore update successful for $userId. Updating local cache.")
            // Update local cache
            val userEntity = userDao.getUserById(userId).firstOrNull()
            userEntity?.let {
                userDao.upsertUser(it.copy(status = status))
                Log.d(TAG, "updateStatus - Updated local cache for $userId with new status.")
            } ?: run {
                Log.d(TAG, "updateStatus - User $userId not in local cache. Fetching and caching.")
                fetchAndCacheRemoteUser(userId)
            }
            return true
        }
        Log.d(TAG, "updateStatus - Firestore update failed for $userId.")
        return false
    }

    override fun getCurrentUserId(): String? {
        Log.d(TAG, "getCurrentUserId called. Current Firebase user: ${firebaseAuth.currentUser?.uid ?: "null"}")
        return firebaseAuth.currentUser?.uid
    }
}

private fun UserEntity.toDomainModel(): User {
    return User(
        userId = this.userId,
        username = this.username,
        avatarUrl = this.avatarUrl,
        status = this.status,
        email = this.email
    )
}

private fun UserDto.toEntity(): UserEntity {
    return UserEntity(
        userId = this.userId,
        username = this.username,
        avatarUrl = this.avatarUrl,
        status = this.status,
        email = this.email
    )
}

// Added DTO to Domain model mapping
private fun UserDto.toDomainModel(): User {
    return User(
        userId = this.userId,
        username = this.username,
        avatarUrl = this.avatarUrl,
        status = this.status,
        email = this.email
    )
}
