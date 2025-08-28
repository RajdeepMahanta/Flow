package com.rajdeep.flow.data.remote.firebase.firestore

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.toObject
import com.rajdeep.flow.data.remote.dto.NotificationDto
import com.rajdeep.flow.domain.model.Notification
import com.rajdeep.flow.domain.model.NotificationType
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.Date
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationFirestoreRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {

    private val notificationsCollection = firestore.collection("notifications")

    /**
     * Gets all notifications for a specific user, ordered by timestamp (newest first).
     */
    fun getUserNotifications(userId: String): Flow<List<NotificationDto>> = callbackFlow {
        android.util.Log.d("NotificationFirestore", "🔍 Setting up notification listener for user: $userId")

        val listenerRegistration = firestore.collection("users")
            .document(userId)
            .collection("notifications")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    android.util.Log.e("NotificationFirestore", "❌ Error getting notifications: ${error.message}")
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    android.util.Log.d("NotificationFirestore", "📥 Received ${snapshot.documents.size} notification documents from Firebase")

                    val notifications = snapshot.documents.mapNotNull { doc ->
                        android.util.Log.d("NotificationFirestore", "📄 Processing document: ${doc.id}")
                        android.util.Log.d("NotificationFirestore", "📄 Document data: ${doc.data}")

                        try {
                            val notification = doc.toObject<NotificationDto>()
                            if (notification != null) {
                                notification.notificationId = doc.id
                                android.util.Log.d("NotificationFirestore", "✅ Successfully converted notification: ${notification.type} - ${notification.title}")
                                notification
                            } else {
                                android.util.Log.w("NotificationFirestore", "⚠️ Failed to convert document ${doc.id} to NotificationDto")
                                null
                            }
                        } catch (e: Exception) {
                            android.util.Log.e("NotificationFirestore", "❌ Exception converting document ${doc.id}: ${e.message}", e)
                            null
                        }
                    }

                    android.util.Log.d("NotificationFirestore", "📋 Successfully converted ${notifications.size} notifications")
                    notifications.forEach { notification ->
                        android.util.Log.d("NotificationFirestore", "📋 - ${notification.type}: ${notification.title}")
                    }

                    trySend(notifications)
                } else {
                    android.util.Log.w("NotificationFirestore", "⚠️ Received null snapshot for user: $userId")
                    trySend(emptyList())
                }
            }

        awaitClose {
            android.util.Log.d("NotificationFirestore", "🔒 Closing notification listener for user: $userId")
            listenerRegistration.remove()
        }
    }

    /**
     * Creates a new notification.
     */
    suspend fun createNotification(notification: NotificationDto, recipientUserId: String): Boolean {
        return try {
            val notificationData = notification.copy(
                notificationId = UUID.randomUUID().toString(),
                timestamp = Date(),
                createdAt = Date()
            )

            android.util.Log.d("NotificationFirestore", "🔄 Creating notification for user: $recipientUserId")
            android.util.Log.d("NotificationFirestore", "📋 Notification ID: ${notificationData.notificationId}")
            android.util.Log.d("NotificationFirestore", "📋 Notification type: ${notificationData.type}")
            android.util.Log.d("NotificationFirestore", "📋 Title: '${notificationData.title}'")
            android.util.Log.d("NotificationFirestore", "📋 Message: '${notificationData.message}'")
            android.util.Log.d("NotificationFirestore", "🗂️ Writing ONLY to user subcollection: users/$recipientUserId/notifications/${notificationData.notificationId}")

            // Ensure user document exists first
            val userDocRef = firestore.collection("users").document(recipientUserId)
            try {
                val userSnapshot = userDocRef.get().await()
                if (!userSnapshot.exists()) {
                    android.util.Log.w("NotificationFirestore", "⚠️ User document does not exist for: $recipientUserId - creating minimal user doc")
                    userDocRef.set(mapOf("created_at" to Date())).await()
                    android.util.Log.d("NotificationFirestore", "✅ Created minimal user document for: $recipientUserId")
                } else {
                    android.util.Log.d("NotificationFirestore", "✅ User document exists for: $recipientUserId")
                }
            } catch (e: Exception) {
                android.util.Log.e("NotificationFirestore", "❌ Failed to check/create user document: ${e.message}")
                return false
            }

            // Create notification document ONLY in user's notifications subcollection
            try {
                firestore.collection("users")
                    .document(recipientUserId)
                    .collection("notifications")
                    .document(notificationData.notificationId)
                    .set(notificationData)
                    .await()

                android.util.Log.d("NotificationFirestore", "✅ Successfully wrote notification to user subcollection!")
                android.util.Log.d("NotificationFirestore", "🎉 Notification creation completed successfully for user: $recipientUserId")
                return true
            } catch (e: Exception) {
                android.util.Log.e("NotificationFirestore", "❌ Failed to write to user subcollection: ${e.message}", e)
                return false
            }

        } catch (e: Exception) {
            android.util.Log.e("NotificationFirestore", "❌ Failed to create notification for user $recipientUserId: ${e.message}", e)
            false
        }
    }

    /**
     * Marks a notification as read.
     */
    suspend fun markNotificationAsRead(notificationId: String, userId: String): Boolean {
        return try {
            var primaryUpdateSuccess = false
            var secondaryUpdateSuccess = false

            // Update in user's notifications subcollection (primary operation)
            try {
                firestore.collection("users")
                    .document(userId)
                    .collection("notifications")
                    .document(notificationId)
                    .update("is_read", true)
                    .await()
                primaryUpdateSuccess = true
                android.util.Log.d("NotificationFirestore", "✅ Primary update successful: user subcollection")
            } catch (e: Exception) {
                android.util.Log.e("NotificationFirestore", "❌ Primary update failed: ${e.message}")
            }

            // Update in main notifications collection (secondary operation)
            try {
                notificationsCollection
                    .document(notificationId)
                    .update("is_read", true)
                    .await()
                secondaryUpdateSuccess = true
                android.util.Log.d("NotificationFirestore", "✅ Secondary update successful: main collection")
            } catch (e: Exception) {
                android.util.Log.w("NotificationFirestore", "⚠️ Secondary update failed: ${e.message}")
            }

            // Return true if primary operation succeeded (this is what the UI shows)
            // Log warning if secondary failed but don't fail the entire operation
            if (primaryUpdateSuccess && !secondaryUpdateSuccess) {
                android.util.Log.w("NotificationFirestore", "⚠️ Notification marked as read in user collection but failed to update main collection")
            }

            primaryUpdateSuccess
        } catch (e: Exception) {
            android.util.Log.e("NotificationFirestore", "Failed to mark notification as read: ${e.message}")
            false
        }
    }

    /**
     * Marks a notification as unread.
     */
    suspend fun markNotificationAsUnread(notificationId: String, userId: String): Boolean {
        return try {
            var primaryUpdateSuccess = false
            var secondaryUpdateSuccess = false

            // Update in user's notifications subcollection (primary operation)
            try {
                firestore.collection("users")
                    .document(userId)
                    .collection("notifications")
                    .document(notificationId)
                    .update("is_read", false)
                    .await()
                primaryUpdateSuccess = true
                android.util.Log.d("NotificationFirestore", "✅ Primary update successful: marked as unread in user subcollection")
            } catch (e: Exception) {
                android.util.Log.e("NotificationFirestore", "❌ Primary update failed: ${e.message}")
            }

            // Update in main notifications collection (secondary operation)
            try {
                notificationsCollection
                    .document(notificationId)
                    .update("is_read", false)
                    .await()
                secondaryUpdateSuccess = true
                android.util.Log.d("NotificationFirestore", "✅ Secondary update successful: marked as unread in main collection")
            } catch (e: Exception) {
                android.util.Log.w("NotificationFirestore", "⚠️ Secondary update failed: ${e.message}")
            }

            // Return true if primary operation succeeded (this is what the UI shows)
            if (primaryUpdateSuccess && !secondaryUpdateSuccess) {
                android.util.Log.w("NotificationFirestore", "⚠️ Notification marked as unread in user collection but failed to update main collection")
            }

            primaryUpdateSuccess
        } catch (e: Exception) {
            android.util.Log.e("NotificationFirestore", "Failed to mark notification as unread: ${e.message}")
            false
        }
    }

    /**
     * Marks all notifications as read for a user.
     */
    suspend fun markAllNotificationsAsRead(userId: String): Boolean {
        return try {
            val userNotifications = firestore.collection("users")
                .document(userId)
                .collection("notifications")
                .whereEqualTo("is_read", false)
                .get()
                .await()

            val batch = firestore.batch()

            userNotifications.documents.forEach { doc ->
                batch.update(doc.reference, "is_read", true)
                // Also update in main collection
                batch.update(notificationsCollection.document(doc.id), "is_read", true)
            }

            batch.commit().await()
            true
        } catch (e: Exception) {
            android.util.Log.e("NotificationFirestore", "Failed to mark all notifications as read: ${e.message}")
            false
        }
    }

    /**
     * Deletes a notification.
     */
    suspend fun deleteNotification(notificationId: String, userId: String): Boolean {
        return try {
            android.util.Log.d("NotificationFirestore", "🗑️ Deleting notification $notificationId for user: $userId")

            // Only delete from user's notifications subcollection
            // DO NOT delete from main notifications collection to preserve it for other users
            firestore.collection("users")
                .document(userId)
                .collection("notifications")
                .document(notificationId)
                .delete()
                .await()

            android.util.Log.d("NotificationFirestore", "✅ Successfully deleted notification $notificationId from user $userId's collection")
            true
        } catch (e: Exception) {
            android.util.Log.e("NotificationFirestore", "❌ Failed to delete notification $notificationId for user $userId: ${e.message}")
            false
        }
    }

    /**
     * Test method to create a simple notification for debugging
     */
    suspend fun createTestNotification(recipientUserId: String): Boolean {
        android.util.Log.d("NotificationFirestore", "🧪 Creating TEST notification for user: $recipientUserId")

        val testNotification = NotificationDto(
            notificationId = "test_${System.currentTimeMillis()}",
            type = "SERVER_JOINED",
            title = "Test Notification",
            message = "This is a test notification to verify the system works",
            timestamp = Date(),
            isRead = false,
            relatedEntityId = "test_server",
            relatedEntityName = "Test Server",
            userId = "test_user",
            username = "Test User",
            channelType = null,
            createdAt = Date()
        )

        return createNotification(testNotification, recipientUserId)
    }

    /**
     * Simple debug method to test Firebase write operations directly
     */
    suspend fun debugFirebaseWrite(userId: String): Boolean {
        android.util.Log.d("NotificationFirestore", "🧪 DEBUG: Testing Firebase write for user: $userId")

        return try {
            val testData = mapOf(
                "test_field" to "test_value",
                "timestamp" to Date(),
                "debug" to true
            )

            // Test write to user document
            firestore.collection("users")
                .document(userId)
                .collection("notifications")
                .document("debug_test_${System.currentTimeMillis()}")
                .set(testData)
                .await()

            android.util.Log.d("NotificationFirestore", "✅ DEBUG: Firebase write test successful!")
            true
        } catch (e: Exception) {
            android.util.Log.e("NotificationFirestore", "❌ DEBUG: Firebase write test failed: ${e.message}", e)
            false
        }
    }

    /**
     * Helper function to convert NotificationDto to Map for Firestore.
     */
    private fun NotificationDto.toMap(): Map<String, Any?> {
        return mapOf(
            "notification_id" to notificationId,
            "type" to type,
            "title" to title,
            "message" to message,
            "timestamp" to timestamp,
            "is_read" to isRead,
            "related_entity_id" to relatedEntityId,
            "related_entity_name" to relatedEntityName,
            "user_id" to userId,
            "username" to username,
            "channel_type" to channelType,
            "created_at" to createdAt
        )
    }
}
