package com.rajdeep.flow.domain.usecase.message

import com.rajdeep.flow.domain.repository.MessageRepository
import javax.inject.Inject

/**
 * Use case for deleting an attachment from a message.
 */
class DeleteMessageAttachmentUseCase @Inject constructor(
    private val messageRepository: MessageRepository
) {

    /**
     * Deletes an attachment from a specific message.
     *
     * @param serverId The ID of the server where the message exists.
     * @param channelId The ID of the channel where the message exists.
     * @param messageId The ID of the message from which to delete the attachment.
     * @param attachmentUrl The URL of the attachment to be deleted from storage.
     * @param currentUserId The ID of the user attempting to delete the attachment,
     *                      for authorization purposes (must be the message author).
     * @return True if the attachment was successfully deleted from storage and its reference
     *         removed from the message, false otherwise.
     */
    suspend operator fun invoke(
        serverId: String,
        channelId: String,
        messageId: String,
        attachmentUrl: String,
        currentUserId: String
    ): Boolean {
        // Basic validation (can be expanded)
        if (serverId.isBlank() || channelId.isBlank() || messageId.isBlank() || attachmentUrl.isBlank() || currentUserId.isBlank()) {
            // Log an error or return false, depending on desired strictness
            android.util.Log.e("DeleteMessageAttachmentUseCase", "Validation failed: One or more parameters are blank.")
            return false
        }
        return messageRepository.deleteMessageAttachment(serverId, channelId, messageId, attachmentUrl, currentUserId)
    }
}
