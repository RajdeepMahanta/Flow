package com.rajdeep.flow.domain.usecase.server

import com.rajdeep.flow.domain.model.NotificationType
import com.rajdeep.flow.domain.model.Server
import com.rajdeep.flow.domain.repository.NotificationRepository
import com.rajdeep.flow.domain.repository.ServerRepository
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject

/**
 * A use case for changing the icon of an existing server.
 *
 * This class encapsulates the business logic for server icon updates and provides
 * a clean interface for the presentation layer to change server icons.
 */
class ChangeServerIconUseCase @Inject constructor(
    private val serverRepository: ServerRepository,
    private val notificationRepository: NotificationRepository
) {

    /**
     * Changes the icon of an existing server.
     *
     * @param serverId The ID of the server to update.
     * @param newIconUrl The new icon URL for the server (null to remove icon).
     * @return The updated Server domain model, or null if the update failed.
     */
    suspend operator fun invoke(
        serverId: String,
        newIconUrl: String?
    ): Server? {
        // Validate input - allow null for removing icon
        val sanitizedIconUrl = newIconUrl?.trim()?.takeIf { it.isNotEmpty() }

        // Get server members before changing icon (for notification)
        val members = try {
            serverRepository.getServerMembers(serverId).firstOrNull()
        } catch (e: Exception) {
            android.util.Log.w("ChangeServerIconUseCase", "Failed to get server members: ${e.message}")
            null
        }

        val result = serverRepository.changeServerIcon(serverId, sanitizedIconUrl)

        if (result != null) {
            // Create notification for server icon change
            try {
                val memberIds = members?.mapNotNull { it["user_id"] as? String } ?: emptyList()

                notificationRepository.createServerNotification(
                    type = NotificationType.SERVER_ICON_CHANGED,
                    serverId = serverId,
                    serverName = result.name,
                    userId = null, // Server owner/admin - could be enhanced to track who changed icon
                    username = null,
                    targetUserIds = memberIds
                )
                android.util.Log.d("ChangeServerIconUseCase", "Server icon change notification sent to ${memberIds.size} members")
            } catch (e: Exception) {
                android.util.Log.w("ChangeServerIconUseCase", "Failed to create server icon change notification: ${e.message}")
                // Don't fail the entire operation if notification creation fails
            }
        }

        return result
    }
}
