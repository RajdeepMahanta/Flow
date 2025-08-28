package com.rajdeep.flow.domain.usecase.message

import com.rajdeep.flow.domain.model.Message
import com.rajdeep.flow.domain.repository.MessageRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * A use case for getting the list of messages for a channel.
 *
 * This class provides a clean way for the presentation layer to access the message
 * list and to initiate the real-time listener for updates.
 */
class GetMessagesUseCase @Inject constructor(
    private val messageRepository: MessageRepository
) {

    /**
     * Executes the primary logic to get a flow of messages for a channel from the local cache.
     * The UI will collect this Flow to display the message list.
     *
     * @param channelId The ID of the channel for which to retrieve messages.
     * @return A Flow that emits a list of rich Message domain models.
     */
    operator fun invoke(channelId: String): Flow<List<Message>> {
        return messageRepository.getMessages(channelId)
    }

    /**
     * Starts the real-time synchronization of messages from the remote data source.
     * This should be called from a ViewModel's coroutine scope when the user enters a channel.
     *
     * @param scope The CoroutineScope from the ViewModel, which controls the lifecycle of the listener.
     * @param serverId The ID of the server containing the channel.
     * @param channelId The ID of the channel to listen to for new messages.
     */
    fun startMessageSync(scope: CoroutineScope, serverId: String, channelId: String) {
        messageRepository.listenForMessagesAndSync(scope, serverId, channelId)
    }
}
