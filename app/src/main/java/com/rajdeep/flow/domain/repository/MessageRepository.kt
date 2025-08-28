package com.rajdeep.flow.domain.repository

import com.rajdeep.flow.domain.model.Message
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow

/**
 * Interface for the message repository.
 *
 * This defines the contract for all message-related data operations that the domain layer
 * needs, including real-time updates.
 */
interface MessageRepository {

    /**
     * Retrieves a flow of messages for a specific channel.
     * The returned list of messages should be rich, containing full author details.
     *
     * @param channelId The ID of the channel to get messages for.
     * @return A Flow that emits a list of Message domain models.
     */
    fun getMessages(channelId: String): Flow<List<Message>>

    /**
     * Sends a new message to a channel, potentially with an attachment.
     * If an attachment is included, its URL must be pre-uploaded and provided.
     *
     * @param serverId The ID of the server containing the channel.
     * @param channelId The ID of the channel where the message is being sent.
     * @param content The text content of the message.
     * @param authorId The ID of the user sending the message.
     * @param uploadedAttachmentUrl Optional URL of the pre-uploaded attachment.
     * @param attachmentName Optional name of the attached file.
     * @param attachmentType Optional type of the attached file.
     * @return A boolean indicating if the message was sent successfully.
     */
    suspend fun sendMessage(
        serverId: String,
        channelId: String,
        content: String,
        authorId: String,
        uploadedAttachmentUrl: String? = null, // Changed from attachmentUri
        attachmentName: String? = null,
        attachmentType: String? = null
    ): Boolean

    /**
     * Starts listening for real-time message updates from the remote data source and
     * syncs them to the local cache.
     *
     * @param scope The CoroutineScope from the ViewModel. The listener's lifecycle will be
     * tied to this scope. When the scope is cancelled, the listener will be detached.
     * @param serverId The ID of the server containing the channel.
     * @param channelId The ID of the channel to listen to.
     */
    fun listenForMessagesAndSync(scope: CoroutineScope, serverId: String, channelId: String)

    /**
     * Edits an existing message.
     *
     * @param serverId The ID of the server containing the channel.
     * @param messageId The ID of the message to edit.
     * @param channelId The ID of the channel containing the message.
     * @param newContent The new content for the message.
     * @param currentUserId The ID of the user attempting to edit the message.
     * @return A boolean indicating if the message was edited successfully.
     */
    suspend fun editMessage(serverId: String, messageId: String, channelId: String, newContent: String, currentUserId: String): Boolean

    /**
     * Deletes a message.
     *
     * @param serverId The ID of the server containing the channel.
     * @param messageId The ID of the message to delete.
     * @param channelId The ID of the channel containing the message.
     * @param currentUserId The ID of the user attempting to delete the message.
     * @return A boolean indicating if the message was deleted successfully.
     */
    suspend fun deleteMessage(serverId: String, messageId: String, channelId: String, currentUserId: String): Boolean

    /**
     * Deletes an attachment from a message.
     * This involves deleting the file from storage and then deleting the entire message document.
     *
     * @param serverId The ID of the server containing the channel.
     * @param channelId The ID of the channel containing the message.
     * @param messageId The ID of the message from which to delete the attachment.
     * @param attachmentUrl The URL of the attachment to be deleted from storage.
     * @param currentUserId The ID of the user attempting to delete the attachment for authorization.
     * @return True if the attachment was successfully deleted from storage and the message
     *         document deleted from Firestore, false otherwise.
     */
    suspend fun deleteMessageAttachment(serverId: String, channelId: String, messageId: String, attachmentUrl: String, currentUserId: String): Boolean
}
