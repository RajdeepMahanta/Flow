package com.rajdeep.flow.domain.usecase.message

import com.rajdeep.flow.domain.repository.MessageRepository
import javax.inject.Inject

/**
 * A use case for handling the editing of a message.
 *
 * This class encapsulates the specific business logic required to edit a message,
 * such as validating input and checking user permissions.
 */
class EditMessageUseCase @Inject constructor(
    private val messageRepository: MessageRepository
) {

    /**
     * Executes the message editing business logic.
     *
     * @param serverId The ID of the server containing the channel.
     * @param messageId The ID of the message to be edited.
     * @param channelId The ID of the channel containing the message.
     * @param newContent The new content for the message.
     * @param currentUserId The ID of the user attempting the edit.
     * @return A boolean indicating if the operation was successful.
     */
    suspend operator fun invoke(
        serverId: String,
        messageId: String,
        channelId: String,
        newContent: String,
        currentUserId: String
    ): Boolean {
        // Business logic: Ensure IDs are not blank and content is not empty.
        if (serverId.isBlank() || messageId.isBlank() || channelId.isBlank() || newContent.isBlank()) {
            return false
        }

        return messageRepository.editMessage(serverId, messageId, channelId, newContent, currentUserId)
    }
}
