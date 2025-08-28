package com.rajdeep.flow.domain.usecase.notification

import com.rajdeep.flow.domain.model.NotificationType
import com.rajdeep.flow.domain.repository.NotificationRepository
import com.rajdeep.flow.domain.usecase.auth.GetCurrentUserUseCase
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject

/**
 * Use case for creating test notifications to populate the notification screen.
 * This is useful for testing and demonstration purposes.
 */
class CreateTestNotificationsUseCase @Inject constructor(
    private val notificationRepository: NotificationRepository,
    private val getCurrentUserUseCase: GetCurrentUserUseCase
) {
    /**
     * Creates a set of test notifications for the current user.
     */
    suspend operator fun invoke(): Boolean {
        return try {
            val currentUser = getCurrentUserUseCase().firstOrNull()
            if (currentUser == null) {
                android.util.Log.w("CreateTestNotifications", "No current user found")
                return false
            }

            val userId = currentUser.uid
            val testUsername = currentUser.displayName ?: "TestUser"

            android.util.Log.d("CreateTestNotifications", "Starting notification creation for user: $userId")

            // Create server-related test notifications
            android.util.Log.d("CreateTestNotifications", "Creating server notifications...")
            notificationRepository.createServerNotification(
                type = NotificationType.SERVER_CREATED,
                serverId = "test_server_${System.currentTimeMillis()}",
                serverName = "My Awesome Server",
                userId = userId,
                username = testUsername,
                targetUserIds = listOf(userId)
            )
            android.util.Log.d("CreateTestNotifications", "Server CREATED notification sent")

            notificationRepository.createServerNotification(
                type = NotificationType.SERVER_JOINED,
                serverId = "test_server_${System.currentTimeMillis() + 1}",
                serverName = "Gaming Community",
                userId = "other_user_id",
                username = "GamerFriend",
                targetUserIds = listOf(userId)
            )
            android.util.Log.d("CreateTestNotifications", "Server JOINED notification sent")

            // Create channel-related test notifications
            android.util.Log.d("CreateTestNotifications", "Creating channel notifications...")
            notificationRepository.createChannelNotification(
                type = NotificationType.CHANNEL_CREATED,
                channelId = "test_channel_${System.currentTimeMillis()}",
                channelName = "general-chat",
                channelType = "text",
                serverId = "test_server_1",
                serverName = "My Awesome Server",
                userId = userId,
                username = testUsername,
                targetUserIds = listOf(userId)
            )
            android.util.Log.d("CreateTestNotifications", "Text channel CREATED notification sent")

            notificationRepository.createChannelNotification(
                type = NotificationType.CHANNEL_CREATED,
                channelId = "test_channel_${System.currentTimeMillis() + 1}",
                channelName = "voice-lounge",
                channelType = "voice",
                serverId = "test_server_1",
                serverName = "My Awesome Server",
                userId = "other_user_id",
                username = "ChannelMaster",
                targetUserIds = listOf(userId)
            )
            android.util.Log.d("CreateTestNotifications", "Voice channel CREATED notification sent")

            android.util.Log.d("CreateTestNotifications", "All notifications sent successfully to repository")
            true
        } catch (e: Exception) {
            android.util.Log.e("CreateTestNotifications", "Failed to create test notifications: ${e.message}", e)
            false
        }
    }
}
