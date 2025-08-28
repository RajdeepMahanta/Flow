package com.rajdeep.flow.domain.usecase.message

import com.rajdeep.flow.domain.repository.MessageRepository
import javax.inject.Inject

/**
 * A use case for handling the deletion of a message.
 *
 * This class encapsulates the specific business logic required to delete a message,
 * such as validating input and checking user permissions.
 */
class DeleteMessageUseCase @Inject constructor(
    private val messageRepository: MessageRepository
) {

    /**
     * Executes the message deletion business logic.
     *
     * @param serverId The ID of the server containing the channel.
     * @param messageId The ID of the message to be deleted.
     * @param channelId The ID of the channel containing the message.
     * @param currentUserId The ID of the user attempting the deletion.
     * @return A boolean indicating if the operation was successful.
     */
    suspend operator fun invoke(
        serverId: String,
        messageId: String,
        channelId: String,
        currentUserId: String
    ): Boolean {
        // Business logic: Ensure IDs are not blank.
        if (serverId.isBlank() || messageId.isBlank() || channelId.isBlank()) {
            return false
        }

        return messageRepository.deleteMessage(serverId, messageId, channelId, currentUserId)
    }
}
