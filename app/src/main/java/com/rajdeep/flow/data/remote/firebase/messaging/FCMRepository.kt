package com.rajdeep.flow.data.remote.firebase.messaging

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FCMRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    companion object {
        private const val TAG = "FCMRepository"
        private const val COLLECTION_USERS = "users"
        private const val FIELD_FCM_TOKEN = "fcmToken"
        private const val FIELD_LAST_UPDATED = "fcmTokenUpdatedAt"
    }

    /**
     * Save FCM token for a user in Firestore
     */
    suspend fun saveUserFCMToken(userId: String, token: String): Boolean {
        return try {
            Log.d(TAG, "💾 Saving FCM token for user: $userId")

            val updates = mapOf(
                FIELD_FCM_TOKEN to token,
                FIELD_LAST_UPDATED to System.currentTimeMillis()
            )

            firestore.collection(COLLECTION_USERS)
                .document(userId)
                .update(updates)
                .await()

            Log.d(TAG, "✅ FCM token saved successfully for user: $userId")
            true
        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to save FCM token for user $userId: ${e.message}")
            false
        }
    }

    /**
     * Remove FCM token for a user
     */
    suspend fun removeUserFCMToken(userId: String): Boolean {
        return try {
            Log.d(TAG, "🗑️ Removing FCM token for user: $userId")

            val updates = mapOf(
                FIELD_FCM_TOKEN to null,
                FIELD_LAST_UPDATED to System.currentTimeMillis()
            )

            firestore.collection(COLLECTION_USERS)
                .document(userId)
                .update(updates)
                .await()

            Log.d(TAG, "✅ FCM token removed successfully for user: $userId")
            true
        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to remove FCM token for user $userId: ${e.message}")
            false
        }
    }

    /**
     * Get FCM token for a user
     */
    suspend fun getUserFCMToken(userId: String): String? {
        return try {
            Log.d(TAG, "🔍 Getting FCM token for user: $userId")

            val document = firestore.collection(COLLECTION_USERS)
                .document(userId)
                .get()
                .await()

            val token = document.getString(FIELD_FCM_TOKEN)
            Log.d(TAG, if (token != null) "✅ FCM token found for user: $userId" else "⚠️ No FCM token found for user: $userId")
            token
        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to get FCM token for user $userId: ${e.message}")
            null
        }
    }

    /**
     * Get FCM tokens for multiple users (for sending notifications to multiple recipients)
     */
    suspend fun getFCMTokensForUsers(userIds: List<String>): List<String> {
        return try {
            Log.d(TAG, "🔍 Getting FCM tokens for ${userIds.size} users")

            val tokens = mutableListOf<String>()

            // Firestore 'in' queries are limited to 10 items, so we need to batch
            userIds.chunked(10).forEach { chunk ->
                val documents = firestore.collection(COLLECTION_USERS)
                    .whereIn("userId", chunk)
                    .get()
                    .await()

                documents.forEach { document ->
                    document.getString(FIELD_FCM_TOKEN)?.let { token ->
                        tokens.add(token)
                    }
                }
            }

            Log.d(TAG, "✅ Found ${tokens.size} FCM tokens out of ${userIds.size} users")
            tokens
        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to get FCM tokens for users: ${e.message}")
            emptyList()
        }
    }
}
