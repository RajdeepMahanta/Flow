package com.rajdeep.flow.domain.usecase.notification

import com.rajdeep.flow.domain.repository.NotificationRepository
import javax.inject.Inject

/**
 * Use case for marking notifications as read.
 */
class MarkNotificationAsReadUseCase @Inject constructor(
    private val notificationRepository: NotificationRepository
) {
    /**
     * Marks a notification as read.
     *
     * @param notificationId The ID of the notification to mark as read.
     * @param userId The ID of the user.
     * @return True if successful, false otherwise.
     */
    suspend operator fun invoke(notificationId: String, userId: String): Boolean {
        return notificationRepository.markNotificationAsRead(notificationId, userId)
    }
}
