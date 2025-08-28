package com.rajdeep.flow.data.repository

import android.util.Log
import com.google.firebase.auth.FirebaseUser
import com.rajdeep.flow.data.remote.dto.NotificationDto
import com.rajdeep.flow.data.remote.firebase.firestore.NotificationFirestoreRepository
import com.rajdeep.flow.data.remote.firebase.messaging.NotificationPushService
import com.rajdeep.flow.domain.model.Notification
import com.rajdeep.flow.domain.model.NotificationType
import com.rajdeep.flow.domain.repository.NotificationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Date
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationRepositoryImpl @Inject constructor(
    private val notificationFirestoreRepository: NotificationFirestoreRepository,
    private val notificationPushService: NotificationPushService
) : NotificationRepository {

    override fun getUserNotifications(userId: String): Flow<List<Notification>> {
        android.util.Log.d("NotificationRepository", "🔍 Getting notifications for user: $userId")
        return notificationFirestoreRepository.getUserNotifications(userId).map { dtoList ->
            android.util.Log.d("NotificationRepository", "📥 Received ${dtoList.size} DTOs from Firebase")
            val domainNotifications = dtoList.map { dto ->
                android.util.Log.d("NotificationRepository", "🔄 Converting DTO: ${dto.type} - ${dto.title}")
                val domainNotification = dto.toDomain()
                android.util.Log.d("NotificationRepository", "✅ Converted to domain: ${domainNotification.type} - ${domainNotification.title}")
                domainNotification
            }
            android.util.Log.d("NotificationRepository", "📋 Final notification count for UI: ${domainNotifications.size}")
            domainNotifications
        }
    }

    override suspend fun createNotification(notification: Notification): Boolean {
        // This method is not typically used directly, but provided for completeness
        val dto = notification.toDto()
        return notificationFirestoreRepository.createNotification(dto, notification.userId ?: "")
    }

    override suspend fun markNotificationAsRead(notificationId: String, userId: String): Boolean {
        return notificationFirestoreRepository.markNotificationAsRead(notificationId, userId)
    }

    override suspend fun markNotificationAsUnread(notificationId: String, userId: String): Boolean {
        return notificationFirestoreRepository.markNotificationAsUnread(notificationId, userId)
    }

    override suspend fun markAllNotificationsAsRead(userId: String): Boolean {
        return notificationFirestoreRepository.markAllNotificationsAsRead(userId)
    }

    override suspend fun deleteNotification(notificationId: String, userId: String): Boolean {
        return notificationFirestoreRepository.deleteNotification(notificationId, userId)
    }

    override suspend fun createServerNotification(
        type: NotificationType,
        serverId: String,
        serverName: String,
        userId: String?,
        username: String?,
        targetUserIds: List<String>
    ) {
        android.util.Log.d("NotificationRepository", "Creating server notification: type=$type, server=$serverName, targetUsers=${targetUserIds.size}")
        android.util.Log.d("NotificationRepository", "Target user IDs: $targetUserIds")

        val (title, message) = generateServerNotificationContent(type, serverName, username)

        val notificationDto = NotificationDto(
            notificationId = UUID.randomUUID().toString(),
            type = type.name,
            title = title,
            message = message,
            timestamp = Date(),
            isRead = false,
            relatedEntityId = serverId,
            relatedEntityName = serverName,
            userId = userId,
            username = username,
            channelType = null,
            createdAt = Date()
        )

        android.util.Log.d("NotificationRepository", "Created notification DTO: ${notificationDto.notificationId}")
        android.util.Log.d("NotificationRepository", "Notification content - Title: '$title', Message: '$message'")

        // Create notification for each target user
        targetUserIds.forEach { targetUserId ->
            android.util.Log.d("NotificationRepository", "Processing notification for user: $targetUserId")
            try {
                val success = notificationFirestoreRepository.createNotification(notificationDto, targetUserId)
                if (success) {
                    android.util.Log.d("NotificationRepository", "✅ SUCCESS: Created server notification for user: $targetUserId")
                } else {
                    android.util.Log.e("NotificationRepository", "❌ FAILED: Failed to create server notification for user: $targetUserId")
                }
            } catch (e: Exception) {
                android.util.Log.e("NotificationRepository", "Exception creating server notification for user $targetUserId: ${e.message}", e)
            }
        }

        // 🚀 NEW: Send push notifications to all target users
        android.util.Log.d("NotificationRepository", "🚀 Triggering push notifications for ${targetUserIds.size} users")
        notificationPushService.sendServerNotification(
            targetUserIds = targetUserIds,
            type = type,
            serverId = serverId,
            serverName = serverName,
            username = username
        )

        android.util.Log.d("NotificationRepository", "Server notification creation process completed")
    }

    override suspend fun createChannelNotification(
        type: NotificationType,
        channelId: String,
        channelName: String,
        channelType: String,
        serverId: String,
        serverName: String,
        userId: String?,
        username: String?,
        targetUserIds: List<String>
    ) {
        android.util.Log.d("NotificationRepository", "Creating channel notification: type=$type, channel=$channelName, server=$serverName, targetUsers=${targetUserIds.size}")
        android.util.Log.d("NotificationRepository", "Target user IDs: $targetUserIds")

        val (title, message) = generateChannelNotificationContent(type, channelName, channelType, serverName, username)

        val notificationDto = NotificationDto(
            notificationId = UUID.randomUUID().toString(),
            type = type.name,
            title = title,
            message = message,
            timestamp = Date(),
            isRead = false,
            relatedEntityId = channelId,
            relatedEntityName = channelName,
            userId = userId,
            username = username,
            channelType = channelType,
            createdAt = Date()
        )

        android.util.Log.d("NotificationRepository", "Created channel notification DTO: ${notificationDto.notificationId}")
        android.util.Log.d("NotificationRepository", "Channel notification content - Title: '$title', Message: '$message'")

        // Create notification for each target user
        targetUserIds.forEach { targetUserId ->
            android.util.Log.d("NotificationRepository", "Processing channel notification for user: $targetUserId")
            try {
                val success = notificationFirestoreRepository.createNotification(notificationDto, targetUserId)
                if (success) {
                    android.util.Log.d("NotificationRepository", "✅ SUCCESS: Created channel notification for user: $targetUserId")
                } else {
                    android.util.Log.e("NotificationRepository", "❌ FAILED: Failed to create channel notification for user: $targetUserId")
                }
            } catch (e: Exception) {
                android.util.Log.e("NotificationRepository", "Exception creating channel notification for user $targetUserId: ${e.message}", e)
            }
        }

        // 🚀 NEW: Send push notifications to all target users
        android.util.Log.d("NotificationRepository", "🚀 Triggering push notifications for ${targetUserIds.size} users")
        notificationPushService.sendChannelNotification(
            targetUserIds = targetUserIds,
            type = type,
            channelId = channelId,
            channelName = channelName,
            channelType = channelType,
            serverId = serverId,
            serverName = serverName,
            username = username
        )

        android.util.Log.d("NotificationRepository", "Channel notification creation process completed")
    }

    /**
     * Test method to manually create a notification for debugging
     */
    suspend fun createTestServerNotification(userId: String, serverName: String): Boolean {
        android.util.Log.d("NotificationRepository", "🧪 TESTING: Creating test server notification for user: $userId")

        return try {
            createServerNotification(
                type = NotificationType.SERVER_JOINED,
                serverId = "test_server_id",
                serverName = serverName,
                userId = "test_user",
                username = "Test User",
                targetUserIds = listOf(userId)
            )
            android.util.Log.d("NotificationRepository", "✅ TEST: Successfully created test notification")
            true
        } catch (e: Exception) {
            android.util.Log.e("NotificationRepository", "❌ TEST: Failed to create test notification: ${e.message}", e)
            false
        }
    }

    /**
     * Creates a direct user notification that doesn't depend on server membership
     */
    override suspend fun createDirectUserNotification(
        type: NotificationType,
        title: String,
        message: String,
        userId: String,
        relatedEntityId: String,
        relatedEntityName: String
    ): Boolean {
        android.util.Log.d("NotificationRepository", "🎯 Creating DIRECT user notification for: $userId")
        android.util.Log.d("NotificationRepository", "📋 Title: '$title', Message: '$message'")

        return try {
            val notificationDto = NotificationDto(
                notificationId = UUID.randomUUID().toString(),
                type = type.name,
                title = title,
                message = message,
                timestamp = Date(),
                isRead = false,
                relatedEntityId = relatedEntityId,
                relatedEntityName = relatedEntityName,
                userId = userId, // Set the userId properly instead of null
                username = null, // This can remain null for direct notifications
                channelType = null,
                createdAt = Date()
            )

            val success = notificationFirestoreRepository.createNotification(notificationDto, userId)
            if (success) {
                android.util.Log.d("NotificationRepository", "✅ SUCCESS: Created direct notification for user: $userId")
            } else {
                android.util.Log.e("NotificationRepository", "❌ FAILED: Failed to create direct notification for user: $userId")
            }
            success
        } catch (e: Exception) {
            android.util.Log.e("NotificationRepository", "❌ Exception creating direct notification for user $userId: ${e.message}", e)
            false
        }
    }

    private fun generateServerNotificationContent(
        type: NotificationType,
        serverName: String,
        username: String?
    ): Pair<String, String> {
        return when (type) {
            NotificationType.SERVER_JOINED -> {
                val title = "New Member Joined"
                val message = if (username != null) {
                    "$username joined the server \"$serverName\""
                } else {
                    "Someone joined the server \"$serverName\""
                }
                title to message
            }
            NotificationType.SERVER_LEFT -> {
                val title = "Member Left"
                val message = if (username != null) {
                    "$username left the server \"$serverName\""
                } else {
                    "Someone left the server \"$serverName\""
                }
                title to message
            }
            NotificationType.MEMBER_KICKED -> {
                val title = "Member Kicked"
                val message = if (username != null) {
                    "$username was kicked from the server \"$serverName\""
                } else {
                    "A member was kicked from the server \"$serverName\""
                }
                title to message
            }
            NotificationType.SERVER_CREATED -> {
                val title = "Server Created"
                val message = if (username != null) {
                    "$username created the server \"$serverName\""
                } else {
                    "Server \"$serverName\" was created"
                }
                title to message
            }
            NotificationType.SERVER_DELETED -> {
                val title = "Server Deleted"
                val message = if (username != null) {
                    "$username deleted the server \"$serverName\""
                } else {
                    "Server \"$serverName\" was deleted"
                }
                title to message
            }
            NotificationType.SERVER_ICON_CHANGED -> {
                val title = "Server Icon Updated"
                val message = if (username != null) {
                    "$username changed the icon for \"$serverName\""
                } else {
                    "Server icon was changed for \"$serverName\""
                }
                title to message
            }
            NotificationType.SERVER_RENAMED -> {
                val title = "Server Renamed"
                val message = if (username != null) {
                    "$username renamed the server to \"$serverName\""
                } else {
                    "Server was renamed to \"$serverName\""
                }
                title to message
            }
            else -> "Server Update" to "Server \"$serverName\" was updated"
        }
    }

    private fun generateChannelNotificationContent(
        type: NotificationType,
        channelName: String,
        channelType: String,
        serverName: String,
        username: String?
    ): Pair<String, String> {
        val channelTypeText = if (channelType == "voice") "voice channel" else "text channel"

        return when (type) {
            NotificationType.CHANNEL_CREATED -> {
                val title = "Channel Created"
                val message = if (username != null) {
                    "$username created $channelTypeText \"$channelName\" in \"$serverName\""
                } else {
                    "New $channelTypeText \"$channelName\" was created in \"$serverName\""
                }
                title to message
            }
            NotificationType.CHANNEL_DELETED -> {
                val title = "Channel Deleted"
                val message = if (username != null) {
                    "$username deleted $channelTypeText \"$channelName\" from \"$serverName\""
                } else {
                    "The $channelTypeText \"$channelName\" was deleted from \"$serverName\""
                }
                title to message
            }
            NotificationType.CHANNEL_RENAMED -> {
                val title = "Channel Renamed"
                val message = if (username != null) {
                    "$username renamed a $channelTypeText to \"$channelName\" in \"$serverName\""
                } else {
                    "A $channelTypeText was renamed to \"$channelName\" in \"$serverName\""
                }
                title to message
            }
            else -> "Channel Update" to "Channel \"$channelName\" was updated in \"$serverName\""
        }
    }
}

// Extension functions for mapping between domain and DTO
fun NotificationDto.toDomain(): Notification {
    return try {
        Notification(
            notificationId = this.notificationId,
            type = try {
                NotificationType.valueOf(this.type)
            } catch (e: IllegalArgumentException) {
                android.util.Log.w("NotificationDto", "Unknown notification type: ${this.type}, defaulting to SERVER_JOINED")
                NotificationType.SERVER_JOINED // Default fallback
            },
            title = this.title,
            message = this.message,
            timestamp = this.timestamp?.time ?: 0L,
            isRead = this.isRead,
            relatedEntityId = this.relatedEntityId ?: "",
            relatedEntityName = this.relatedEntityName ?: "",
            userId = this.userId,
            username = this.username,
            channelType = this.channelType
        )
    } catch (e: Exception) {
        android.util.Log.e("NotificationDto", "Error converting notification to domain: ${e.message}", e)
        // Return a default notification to prevent the entire list from failing
        Notification(
            notificationId = this.notificationId ?: "unknown",
            type = NotificationType.SERVER_JOINED,
            title = this.title ?: "Unknown Notification",
            message = this.message ?: "An unknown notification occurred",
            timestamp = this.timestamp?.time ?: System.currentTimeMillis(),
            isRead = this.isRead,
            relatedEntityId = this.relatedEntityId ?: "",
            relatedEntityName = this.relatedEntityName ?: "",
            userId = this.userId,
            username = this.username,
            channelType = this.channelType
        )
    }
}

fun Notification.toDto(): NotificationDto {
    return NotificationDto(
        notificationId = this.notificationId,
        type = this.type.name,
        title = this.title,
        message = this.message,
        timestamp = Date(this.timestamp),
        isRead = this.isRead,
        relatedEntityId = this.relatedEntityId,
        relatedEntityName = this.relatedEntityName,
        userId = this.userId,
        username = this.username,
        channelType = this.channelType,
        createdAt = Date(this.timestamp)
    )
}
