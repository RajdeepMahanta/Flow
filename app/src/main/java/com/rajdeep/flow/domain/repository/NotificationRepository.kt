package com.rajdeep.flow.domain.repository

import com.rajdeep.flow.domain.model.Notification
import com.rajdeep.flow.domain.model.NotificationType
import kotlinx.coroutines.flow.Flow

/**
 * Interface for the notification repository.
 *
 * This defines the contract for all notification-related data operations.
 */
interface NotificationRepository {

    /**
     * Gets all notifications for a specific user.
     *
     * @param userId The ID of the user.
     * @return A Flow that emits a list of Notification domain models.
     */
    fun getUserNotifications(userId: String): Flow<List<Notification>>

    /**
     * Creates a new notification.
     *
     * @param notification The notification to create.
     * @return True if the notification was created successfully, false otherwise.
     */
    suspend fun createNotification(notification: Notification): Boolean

    /**
     * Marks a notification as read.
     *
     * @param notificationId The ID of the notification to mark as read.
     * @param userId The ID of the user.
     * @return True if the notification was marked as read successfully, false otherwise.
     */
    suspend fun markNotificationAsRead(notificationId: String, userId: String): Boolean

    /**
     * Marks a notification as unread.
     *
     * @param notificationId The ID of the notification to mark as unread.
     * @param userId The ID of the user.
     * @return True if the notification was marked as unread successfully, false otherwise.
     */
    suspend fun markNotificationAsUnread(notificationId: String, userId: String): Boolean

    /**
     * Marks all notifications as read for a user.
     *
     * @param userId The ID of the user.
     * @return True if all notifications were marked as read successfully, false otherwise.
     */
    suspend fun markAllNotificationsAsRead(userId: String): Boolean

    /**
     * Deletes a notification.
     *
     * @param notificationId The ID of the notification to delete.
     * @param userId The ID of the user.
     * @return True if the notification was deleted successfully, false otherwise.
     */
    suspend fun deleteNotification(notificationId: String, userId: String): Boolean

    /**
     * Creates a notification for server-related events.
     *
     * @param type The type of notification.
     * @param serverId The ID of the server.
     * @param serverName The name of the server.
     * @param userId The ID of the user who triggered the event (optional).
     * @param username The username of the user who triggered the event (optional).
     * @param targetUserIds List of user IDs who should receive this notification.
     */
    suspend fun createServerNotification(
        type: NotificationType,
        serverId: String,
        serverName: String,
        userId: String? = null,
        username: String? = null,
        targetUserIds: List<String>
    )

    /**
     * Creates a notification for channel-related events.
     *
     * @param type The type of notification.
     * @param channelId The ID of the channel.
     * @param channelName The name of the channel.
     * @param channelType The type of channel ("text" or "voice").
     * @param serverId The ID of the server the channel belongs to.
     * @param serverName The name of the server the channel belongs to.
     * @param userId The ID of the user who triggered the event (optional).
     * @param username The username of the user who triggered the event (optional).
     * @param targetUserIds List of user IDs who should receive this notification.
     */
    suspend fun createChannelNotification(
        type: NotificationType,
        channelId: String,
        channelName: String,
        channelType: String,
        serverId: String,
        serverName: String,
        userId: String? = null,
        username: String? = null,
        targetUserIds: List<String>
    )

    /**
     * Creates a direct notification for a specific user that doesn't depend on server membership.
     * This is useful for notifications like being kicked from a server.
     *
     * @param type The type of notification.
     * @param title The title of the notification.
     * @param message The message content of the notification.
     * @param userId The ID of the user who should receive this notification.
     * @param relatedEntityId The ID of the related entity (e.g., serverId).
     * @param relatedEntityName The name of the related entity (e.g., server name).
     * @return True if the notification was created successfully, false otherwise.
     */
    suspend fun createDirectUserNotification(
        type: NotificationType,
        title: String,
        message: String,
        userId: String,
        relatedEntityId: String,
        relatedEntityName: String
    ): Boolean
}
