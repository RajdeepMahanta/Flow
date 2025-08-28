package com.rajdeep.flow.domain.usecase.message

import com.rajdeep.flow.domain.repository.MessageRepository
import javax.inject.Inject

/**
 * A use case for handling the sending of a new message.
 *
 * This class encapsulates the specific business logic required to send a message,
 * such as validating the content or attachment before making the repository call.
 */
class SendMessageUseCase @Inject constructor(
    private val messageRepository: MessageRepository
) {

    /**
     * Executes the business logic for sending a message.
     *
     * @param serverId The ID of the server containing the channel.
     * @param channelId The ID of the channel where the message is being sent.
     * @param content The text content of the message.
     * @param authorId The ID of the user sending the message.
     * @param uploadedAttachmentUrl Optional URL of the pre-uploaded attachment.
     * @param attachmentName Optional name of the attached file (should be present if URL is present).
     * @param attachmentType Optional type of the attached file (should be present if URL is present).
     * @return A boolean indicating if the message was sent successfully.
     */
    suspend operator fun invoke(
        serverId: String,
        channelId: String,
        content: String,
        authorId: String,
        uploadedAttachmentUrl: String? = null, // Changed from attachmentUri
        attachmentName: String? = null,
        attachmentType: String? = null
    ): Boolean {
        // Business logic: Ensure the message content is not just whitespace if there's no attachment.
        if (content.isBlank() && uploadedAttachmentUrl == null) {
            android.util.Log.w("SendMessageUseCase", "Message content is blank and no attachment URL provided.")
            return false
        }

        // If attachment URL is provided, name and type should ideally also be provided.
        if (uploadedAttachmentUrl != null && (attachmentName == null || attachmentType == null)) {
            android.util.Log.w("SendMessageUseCase", "Attachment URL is present, but name or type is missing. Proceeding, but this might be an issue.")
            // Depending on strictness, you might return false here or proceed cautiously.
        }

        // Delegate the actual sending to the repository.
        return messageRepository.sendMessage(
            serverId = serverId,
            channelId = channelId,
            content = content,
            authorId = authorId,
            uploadedAttachmentUrl = uploadedAttachmentUrl, // Pass the URL
            attachmentName = attachmentName,
            attachmentType = attachmentType
        )
    }
}
