package com.rajdeep.flow.domain.usecase.server

import com.rajdeep.flow.domain.model.NotificationType
import com.rajdeep.flow.domain.model.Server
import com.rajdeep.flow.domain.repository.NotificationRepository
import com.rajdeep.flow.domain.repository.ServerRepository
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject

/**
 * A use case for renaming an existing server.
 *
 * This class encapsulates the business logic for server renaming and provides
 * a clean interface for the presentation layer to rename servers.
 */
class RenameServerUseCase @Inject constructor(
    private val serverRepository: ServerRepository,
    private val notificationRepository: NotificationRepository
) {

    /**
     * Renames an existing server.
     *
     * @param serverId The ID of the server to rename.
     * @param newServerName The new name for the server.
     * @return The updated Server domain model, or null if renaming failed.
     */
    suspend operator fun invoke(
        serverId: String,
        newServerName: String
    ): Server? {
        // Validate input
        if (newServerName.isBlank()) return null

        // Trim whitespace and validate length
        val sanitizedName = newServerName.trim()
        if (sanitizedName.length > 100) return null // Reasonable server name limit

        // Get server members before renaming (for notification)
        val members = try {
            serverRepository.getServerMembers(serverId).firstOrNull()
        } catch (e: Exception) {
            android.util.Log.w("RenameServerUseCase", "Failed to get server members: ${e.message}")
            null
        }

        val result = serverRepository.renameServer(serverId, sanitizedName)

        if (result != null) {
            // Create notification for server rename
            try {
                val memberIds = members?.mapNotNull { it["user_id"] as? String } ?: emptyList()

                notificationRepository.createServerNotification(
                    type = NotificationType.SERVER_RENAMED,
                    serverId = serverId,
                    serverName = sanitizedName,
                    userId = null, // Server owner/admin - could be enhanced to track who renamed
                    username = null,
                    targetUserIds = memberIds
                )
                android.util.Log.d("RenameServerUseCase", "Server rename notification sent to ${memberIds.size} members")
            } catch (e: Exception) {
                android.util.Log.w("RenameServerUseCase", "Failed to create server rename notification: ${e.message}")
                // Don't fail the entire operation if notification creation fails
            }
        }

        return result
    }
}
