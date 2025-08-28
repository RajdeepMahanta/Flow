package com.rajdeep.flow.domain.usecase.channel

import com.rajdeep.flow.domain.model.Channel
import com.rajdeep.flow.domain.model.NotificationType
import com.rajdeep.flow.domain.repository.ChannelRepository
import com.rajdeep.flow.domain.repository.NotificationRepository
import com.rajdeep.flow.domain.repository.ServerRepository
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject

/**
 * A use case for renaming an existing channel.
 *
 * This class encapsulates the business logic for channel renaming and provides
 * a clean interface for the presentation layer to rename channels.
 */
class RenameChannelUseCase @Inject constructor(
    private val channelRepository: ChannelRepository,
    private val notificationRepository: NotificationRepository,
    private val serverRepository: ServerRepository
) {

    /**
     * Renames an existing channel.
     *
     * @param serverId The ID of the server containing the channel.
     * @param channelId The ID of the channel to rename.
     * @param newChannelName The new name for the channel (without # prefix).
     * @param userId The ID of the user performing the rename operation.
     * @return The updated Channel domain model, or null if renaming failed.
     */
    suspend operator fun invoke(
        serverId: String,
        channelId: String,
        newChannelName: String,
        userId: String
    ): Channel? {
        // Validate input
        if (newChannelName.isBlank()) return null

        // Sanitize channel name (remove special characters, convert to lowercase)
        val sanitizedName = newChannelName.trim()
            .lowercase()
            .replace(Regex("[^a-z0-9-_]"), "-")
            .replace(Regex("-+"), "-")
            .removePrefix("-")
            .removeSuffix("-")

        if (sanitizedName.isBlank()) return null

        val updatedChannel = channelRepository.renameChannel(serverId, channelId, sanitizedName)

        if (updatedChannel != null) {
            // Create notification for channel rename
            try {
                // Get server info and members for notification
                val memberIds = mutableListOf<String>()
                var serverName = "Unknown Server"

                // Get server name and member IDs - use firstOrNull() to properly wait for data
                try {
                    val allServers = serverRepository.getUserServers(userId).firstOrNull()
                    allServers?.let { servers ->
                        val server = servers.find { it.serverId == serverId }
                        if (server != null) {
                            serverName = server.name
                        }
                    }

                    val members = serverRepository.getServerMembers(serverId).firstOrNull()
                    members?.let { memberList ->
                        memberIds.addAll(memberList.mapNotNull { it["user_id"] as? String })
                    }
                    android.util.Log.d("RenameChannelUseCase", "Found ${memberIds.size} members to notify: $memberIds")
                } catch (e: Exception) {
                    android.util.Log.w("RenameChannelUseCase", "Could not get server info: ${e.message}")
                }

                notificationRepository.createChannelNotification(
                    type = NotificationType.CHANNEL_RENAMED,
                    channelId = channelId,
                    channelName = sanitizedName,
                    channelType = updatedChannel.type.lowercase(),
                    serverId = serverId,
                    serverName = serverName,
                    userId = null, // Will be populated by the repository
                    username = null, // Will be populated by the repository
                    targetUserIds = memberIds
                )
                android.util.Log.d("RenameChannelUseCase", "Channel rename notification sent")
            } catch (e: Exception) {
                android.util.Log.w("RenameChannelUseCase", "Failed to create channel rename notification: ${e.message}")
                // Don't fail the entire operation if notification creation fails
            }
        }

        return updatedChannel
    }
}
