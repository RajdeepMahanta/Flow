package com.rajdeep.flow.domain.usecase.channel

import com.rajdeep.flow.domain.model.Channel
import com.rajdeep.flow.domain.repository.ChannelRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * A use case for getting the list of channels for a specific server.
 *
 * This class provides a clean way for the presentation layer to access the channel
 * list and to trigger a refresh of that list from the remote data source.
 */
class GetChannelsUseCase @Inject constructor(
    private val channelRepository: ChannelRepository
) {

    /**
     * Executes the primary logic to get a flow of channels for a server from the local cache.
     * The UI will collect this Flow to display the channel list.
     *
     * @param serverId The ID of the server for which to retrieve channels.
     * @return A Flow that emits a list of Channel domain models.
     */
    operator fun invoke(serverId: String): Flow<List<Channel>> {
        return channelRepository.getChannelsForServer(serverId)
    }

    /**
     * Triggers a refresh of the channels for a specific server from the remote data source.
     * This should be called when the user selects a server to ensure they see the latest
     * channel list.
     *
     * @param serverId The ID of the server whose channels need to be refreshed.
     */
    suspend fun refresh(serverId: String) {
        channelRepository.refreshChannelsForServer(serverId)
    }
}
