package com.rajdeep.flow.domain.usecase.server

import com.rajdeep.flow.domain.model.NotificationType
import com.rajdeep.flow.domain.repository.NotificationRepository
import com.rajdeep.flow.domain.repository.ServerRepository
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject

/**
 * A use case for deleting an existing server.
 *
 * This class encapsulates the business logic for server deletion and provides
 * a clean interface for the presentation layer to delete servers.
 */
class DeleteServerUseCase @Inject constructor(
    private val serverRepository: ServerRepository,
    private val notificationRepository: NotificationRepository
) {

    /**
     * Deletes an existing server.
     *
     * @param serverId The ID of the server to delete.
     * @return True if the server was deleted successfully, false otherwise.
     */
    suspend operator fun invoke(serverId: String): Boolean {
        // Validate input
        if (serverId.isBlank()) return false

        // Get server members and info before deletion (for notification)
        val members = try {
            serverRepository.getServerMembers(serverId).firstOrNull()
        } catch (e: Exception) {
            android.util.Log.w("DeleteServerUseCase", "Failed to get server members: ${e.message}")
            null
        }

        // Get server name before deletion
        val serverName = try {
            // Fetch the server details to get the actual name before deletion
            val server = serverRepository.getServerById(serverId)
            server?.name ?: "Unknown Server"
        } catch (e: Exception) {
            android.util.Log.w("DeleteServerUseCase", "Failed to get server name: ${e.message}")
            "Unknown Server"
        }

        val success = serverRepository.deleteServer(serverId)

        if (success) {
            // Create notification for server deletion
            try {
                val memberIds = members?.mapNotNull { it["user_id"] as? String } ?: emptyList()

                notificationRepository.createServerNotification(
                    type = NotificationType.SERVER_DELETED,
                    serverId = serverId,
                    serverName = serverName,
                    userId = null, // Server owner/admin - could be enhanced to track who deleted
                    username = null,
                    targetUserIds = memberIds
                )
                android.util.Log.d("DeleteServerUseCase", "Server deletion notification sent to ${memberIds.size} members")
            } catch (e: Exception) {
                android.util.Log.w("DeleteServerUseCase", "Failed to create server deletion notification: ${e.message}")
                // Don't fail the entire operation if notification creation fails
            }
        }

        return success
    }
}
