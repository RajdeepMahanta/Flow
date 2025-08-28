package com.rajdeep.flow.domain.model

/**
 * Represents a notification in the domain layer.
 *
 * @param notificationId The unique identifier for the notification.
 * @param type The type of notification (server or channel related).
 * @param title The title/header of the notification.
 * @param message The detailed message of the notification.
 * @param timestamp When the notification was created.
 * @param isRead Whether the notification has been read by the user.
 * @param relatedEntityId The ID of the related entity (serverId, channelId, etc.).
 * @param relatedEntityName The name of the related entity (server name, channel name, etc.).
 * @param userId The ID of the user who triggered the notification (if applicable).
 * @param username The username of the user who triggered the notification (if applicable).
 * @param channelType The type of channel (for channel-related notifications).
 */
data class Notification(
    val notificationId: String,
    val type: NotificationType,
    val title: String,
    val message: String,
    val timestamp: Long,
    val isRead: Boolean = false,
    val relatedEntityId: String,
    val relatedEntityName: String,
    val userId: String? = null,
    val username: String? = null,
    val channelType: String? = null // "text" or "voice" for channel notifications
)

/**
 * Enum representing different types of notifications.
 */
enum class NotificationType {
    SERVER_JOINED,
    SERVER_LEFT,
    MEMBER_KICKED,
    SERVER_CREATED,
    SERVER_DELETED,
    SERVER_ICON_CHANGED,
    SERVER_RENAMED,
    CHANNEL_CREATED,
    CHANNEL_DELETED,
    CHANNEL_RENAMED
}
