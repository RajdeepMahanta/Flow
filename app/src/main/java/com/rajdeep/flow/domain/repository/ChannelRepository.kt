package com.rajdeep.flow.domain.repository

import com.rajdeep.flow.domain.model.Channel
import kotlinx.coroutines.flow.Flow

/**
 * Interface for the channel repository.
 *
 * This defines the contract for all channel-related data operations that the domain layer
 * needs. The data layer will provide a concrete implementation of this interface.
 */
interface ChannelRepository {

    /**
     * Retrieves a flow of all channels for a specific server.
     * The data is sourced from the local cache.
     *
     * @param serverId The ID of the server to get channels for.
     * @return A Flow that emits a list of Channel domain models.
     */
    fun getChannelsForServer(serverId: String): Flow<List<Channel>>

    /**
     * Fetches the latest channel list for a server from the remote data source and
     * updates the local cache.
     *
     * @param serverId The ID of the server whose channels need to be refreshed.
     */
    suspend fun refreshChannelsForServer(serverId: String)

    /**
     * Creates a new channel within a server.
     *
     * @param serverId The ID of the server where the channel will be created.
     * @param channelName The name for the new channel.
     * @param channelType The type of channel ("TEXT" or "VOICE").
     * @return The newly created Channel domain model, or null if the creation failed.
     */
    suspend fun createChannel(serverId: String, channelName: String, channelType: String): Channel?

    /**
     * Deletes a channel from a server.
     *
     * @param serverId The ID of the server from which the channel will be deleted.
     * @param channelId The ID of the channel to delete.
     * @return True if the channel was deleted successfully, false otherwise.
     */
    suspend fun deleteChannel(serverId: String, channelId: String): Boolean

    /**
     * Renames an existing channel within a server.
     *
     * @param serverId The ID of the server containing the channel.
     * @param channelId The ID of the channel to rename.
     * @param newChannelName The new name for the channel.
     * @return The updated Channel domain model, or null if the renaming failed.
     */
    suspend fun renameChannel(serverId: String, channelId: String, newChannelName: String): Channel?
}
