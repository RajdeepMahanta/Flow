package com.rajdeep.flow.domain.usecase.channel

import com.rajdeep.flow.domain.model.Channel
import com.rajdeep.flow.domain.model.NotificationType
import com.rajdeep.flow.domain.repository.ChannelRepository
import com.rajdeep.flow.domain.repository.NotificationRepository
import com.rajdeep.flow.domain.repository.ServerRepository
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject

/**
 * A use case for creating a new channel within a server.
 *
 * This class encapsulates the business logic for channel creation and provides
 * a clean interface for the presentation layer to create channels.
 */
class CreateChannelUseCase @Inject constructor(
    private val channelRepository: ChannelRepository,
    private val notificationRepository: NotificationRepository,
    private val serverRepository: ServerRepository
) {

    /**
     * Creates a new channel in the specified server.
     *
     * @param serverId The ID of the server where the channel will be created.
     * @param channelName The name for the new channel (without # prefix).
     * @param channelType The type of channel ("TEXT" or "VOICE").
     * @param userId The ID of the user creating the channel.
     * @return The newly created Channel domain model, or null if creation failed.
     */
    suspend operator fun invoke(
        serverId: String,
        channelName: String,
        channelType: String,
        userId: String
    ): Channel? {
        // Validate input
        if (channelName.isBlank()) return null
        if (channelType !in listOf("TEXT", "VOICE")) return null

        // Sanitize channel name (remove special characters, convert to lowercase)
        val sanitizedName = channelName.trim()
            .lowercase()
            .replace(Regex("[^a-z0-9-_]"), "-")
            .replace(Regex("-+"), "-")
            .removePrefix("-")
            .removeSuffix("-")

        if (sanitizedName.isBlank()) return null

        val newChannel = channelRepository.createChannel(serverId, sanitizedName, channelType)

        if (newChannel != null) {
            // Create notification for channel creation
            try {
                // Get server info and members for notification
                val memberIds = mutableListOf<String>()
                var serverName = "Unknown Server"

                // Get server name from user servers (simplified approach)
                try {
                    val allServers = serverRepository.getUserServers(userId) // Use actual user ID instead of "temp"
                    allServers.firstOrNull()?.let { servers ->
                        val server = servers.find { it.serverId == serverId }
                        if (server != null) {
                            serverName = server.name
                        }
                    }
                } catch (e: Exception) {
                    android.util.Log.w("CreateChannelUseCase", "Could not get server name: ${e.message}")
                }

                // Get member IDs - use firstOrNull() to get the first emission and wait for it
                try {
                    val members = serverRepository.getServerMembers(serverId).firstOrNull()
                    members?.let { memberList ->
                        memberIds.addAll(memberList.mapNotNull { it["user_id"] as? String })
                    }
                    android.util.Log.d("CreateChannelUseCase", "Found ${memberIds.size} members to notify: $memberIds")
                } catch (e: Exception) {
                    android.util.Log.w("CreateChannelUseCase", "Could not get server members: ${e.message}")
                }

                notificationRepository.createChannelNotification(
                    type = NotificationType.CHANNEL_CREATED,
                    channelId = newChannel.channelId,
                    channelName = sanitizedName,
                    channelType = channelType.lowercase(),
                    serverId = serverId,
                    serverName = serverName,
                    userId = null, // Will be populated by the repository
                    username = null, // Will be populated by the repository
                    targetUserIds = memberIds
                )
                android.util.Log.d("CreateChannelUseCase", "Channel creation notification sent to ${memberIds.size} users")
            } catch (e: Exception) {
                android.util.Log.w("CreateChannelUseCase", "Failed to create channel creation notification: ${e.message}")
                // Don't fail the entire operation if notification creation fails
            }
        }

        return newChannel
    }
}
