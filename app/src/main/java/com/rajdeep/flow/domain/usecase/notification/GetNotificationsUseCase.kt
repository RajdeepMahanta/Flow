package com.rajdeep.flow.domain.usecase.notification

import com.rajdeep.flow.domain.model.Notification
import com.rajdeep.flow.domain.model.NotificationType
import com.rajdeep.flow.domain.repository.NotificationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Use case for getting user notifications.
 * Filters to show only server and channel management notifications.
 */
class GetNotificationsUseCase @Inject constructor(
    private val notificationRepository: NotificationRepository
) {

    // Define the allowed notification types for the notification screen
    private val allowedNotificationTypes = setOf(
        NotificationType.SERVER_JOINED,
        NotificationType.SERVER_LEFT,
        NotificationType.SERVER_CREATED,
        NotificationType.SERVER_DELETED,
        NotificationType.SERVER_ICON_CHANGED,
        NotificationType.SERVER_RENAMED,
        NotificationType.CHANNEL_CREATED,
        NotificationType.CHANNEL_DELETED,
        NotificationType.CHANNEL_RENAMED,
        NotificationType.MEMBER_KICKED
    )

    /**
     * Gets filtered notifications for a specific user.
     * Only returns server and channel management notifications.
     *
     * @param userId The ID of the user.
     * @return A Flow that emits a list of filtered notifications.
     */
    operator fun invoke(userId: String): Flow<List<Notification>> {
        return notificationRepository.getUserNotifications(userId)
            .map { notifications ->
                notifications.filter { notification ->
                    notification.type in allowedNotificationTypes
                }.sortedByDescending { it.timestamp } // Sort by newest first
            }
    }
}
