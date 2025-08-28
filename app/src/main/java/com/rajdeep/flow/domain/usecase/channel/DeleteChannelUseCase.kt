package com.rajdeep.flow.domain.usecase.channel

import com.rajdeep.flow.domain.model.NotificationType
import com.rajdeep.flow.domain.repository.ChannelRepository
import com.rajdeep.flow.domain.repository.NotificationRepository
import com.rajdeep.flow.domain.repository.ServerRepository
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject

/**
 * Use case for deleting a channel from a server.
 */
class DeleteChannelUseCase @Inject constructor(
    private val channelRepository: ChannelRepository,
    private val notificationRepository: NotificationRepository,
    private val serverRepository: ServerRepository
) {

    /**
     * Deletes a channel from a server.
     *
     * @param serverId The ID of the server from which to delete the channel.
     * @param channelId The ID of the channel to delete.
     * @param userId The ID of the user performing the deletion.
     * @return True if the channel was deleted successfully, false otherwise.
     */
    suspend operator fun invoke(serverId: String, channelId: String, userId: String): Boolean {
        return try {
            // Get channel info before deletion for notification
            var channelName = "Unknown Channel"
            var channelType = "text"
            var serverName = "Unknown Server"

            // Find the channel to get its details - use firstOrNull() to properly wait for data
            try {
                val channelList = channelRepository.getChannelsForServer(serverId).firstOrNull()
                channelList?.let { channels ->
                    val channel = channels.find { it.channelId == channelId }
                    if (channel != null) {
                        channelName = channel.name
                        channelType = channel.type.lowercase()
                    }
                }
            } catch (e: Exception) {
                android.util.Log.w("DeleteChannelUseCase", "Could not get channel info: ${e.message}")
            }

            // Get server info and members for notification
            val memberIds = mutableListOf<String>()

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
                android.util.Log.d("DeleteChannelUseCase", "Found ${memberIds.size} members to notify: $memberIds")
            } catch (e: Exception) {
                android.util.Log.w("DeleteChannelUseCase", "Could not get server info: ${e.message}")
            }

            // Delete the channel
            val success = channelRepository.deleteChannel(serverId, channelId)

            if (success) {
                // Create notification for channel deletion
                try {
                    notificationRepository.createChannelNotification(
                        type = NotificationType.CHANNEL_DELETED,
                        channelId = channelId,
                        channelName = channelName,
                        channelType = channelType,
                        serverId = serverId,
                        serverName = serverName,
                        userId = null, // Will be populated by the repository
                        username = null, // Will be populated by the repository
                        targetUserIds = memberIds
                    )
                    android.util.Log.d("DeleteChannelUseCase", "Channel deletion notification sent")
                } catch (e: Exception) {
                    android.util.Log.w("DeleteChannelUseCase", "Failed to create channel deletion notification: ${e.message}")
                    // Don't fail the entire operation if notification creation fails
                }
            }

            success
        } catch (e: Exception) {
            android.util.Log.e("DeleteChannelUseCase", "Failed to delete channel: ${e.message}")
            false
        }
    }
}
