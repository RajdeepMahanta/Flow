package com.rajdeep.flow.data.remote.firebase.firestore

import com.google.firebase.auth.FirebaseUser
import com.rajdeep.flow.data.remote.dto.UserDto
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for handling user data in Firestore.
 * This class abstracts the data source (Firestore) for user-related operations.
 *
 * @Inject constructor tells Hilt how to create an instance of this class.
 * @Singleton ensures a single instance throughout the app's lifecycle.
 */
@Singleton
class UserFirestoreRepository @Inject constructor(
    private val firestoreManager: FirestoreManager
) {

    /**
     * Creates a new user document in the 'users' collection in Firestore.
     * This is typically called right after a new user successfully registers.
     *
     * @param firebaseUser The FirebaseUser object obtained after registration.
     * @param username The chosen username for the new user.
     * @return A boolean indicating whether the user document was created successfully.
     */
    suspend fun createUser(firebaseUser: FirebaseUser, username: String): Boolean { // Added username parameter
        val userDto = UserDto(
            userId = firebaseUser.uid,
            username = username, // Use the provided username
            email = firebaseUser.email ?: "",
            avatarUrl = firebaseUser.photoUrl?.toString(),
            status = "Online"
        )
        return firestoreManager.setDocument(
            collectionPath = FirestoreCollections.USERS,
            docId = firebaseUser.uid,
            data = userDto
        )
    }

    /**
     * Retrieves a user's profile data from Firestore.
     *
     * @param userId The unique ID of the user to fetch.
     * @return A UserDto object if the user is found, otherwise null.
     */
    suspend fun getUser(userId: String): UserDto? {
        return firestoreManager.getDocument(
            collectionPath = FirestoreCollections.USERS,
            docId = userId
        )
    }

    /**
     * Updates a user's profile data in Firestore.
     *
     * @param userId The ID of the user to update.
     * @param updatedData A map containing the fields to update. Using a map allows for
     * updating only specific fields without overwriting the entire document.
     * @return A boolean indicating if the update was successful.
     */
    suspend fun updateUser(userId: String, updatedData: Map<String, Any?>): Boolean {
        return try {
            android.util.Log.d("UserFirestore", "Updating user $userId with data: $updatedData")
            firestoreManager.getCollectionReference(FirestoreCollections.USERS)
                .document(userId)
                .update(updatedData)
                .await() // This was missing - need to await the Firebase operation!
            android.util.Log.d("UserFirestore", "Successfully updated user $userId in Firebase")
            true
        } catch (e: Exception) {
            android.util.Log.e("UserFirestore", "Failed to update user $userId in Firebase: ${e.message}", e)
            false
        }
    }

    /**
     * Updates a user's username in Firestore.
     *
     * @param userId The ID of the user to update.
     * @param newUsername The new username.
     * @return A boolean indicating if the update was successful.
     */
    suspend fun updateUsername(userId: String, newUsername: String): Boolean {
        val updates = mapOf("username" to newUsername)
        return updateUser(userId, updates)
    }

    /**
     * Updates a user's avatar URL in Firestore.
     *
     * @param userId The ID of the user to update.
     * @param avatarUrl The new avatar URL, or null to remove the avatar.
     * @return A boolean indicating if the update was successful.
     */
    suspend fun updateAvatarUrl(userId: String, avatarUrl: String?): Boolean {
        val updates = mapOf<String, Any?>("avatarUrl" to avatarUrl)
        return updateUser(userId, updates)
    }

    /**
     * Updates a user's status in Firestore.
     *
     * @param userId The ID of the user to update.
     * @param status The new status (e.g., "Online", "Busy", "Invisible").
     * @return A boolean indicating if the update was successful.
     */
    suspend fun updateStatus(userId: String, status: String): Boolean {
        val updates = mapOf("status" to status)
        return updateUser(userId, updates)
    }
}
