package com.rajdeep.flow.data.repository

import android.util.Log
import com.rajdeep.flow.data.local.dao.MessageDao
import com.rajdeep.flow.data.local.dao.UserDao
import com.rajdeep.flow.data.local.entities.MessageEntity
import com.rajdeep.flow.data.remote.dto.MessageDto
import com.rajdeep.flow.data.remote.firebase.firestore.MessageFirestoreRepository
import com.rajdeep.flow.domain.model.Message
import com.rajdeep.flow.domain.model.User
import com.rajdeep.flow.domain.repository.MessageRepository
import com.rajdeep.flow.domain.repository.StorageRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import java.util.Date
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of the MessageRepository interface.
 * This class is the single source of truth for message data, coordinating between
 * real-time remote updates (Firestore) and the local cache (Room).
 *
 * @Inject constructor tells Hilt how to create an instance of this class.
 * @Singleton ensures a single instance throughout the app's lifecycle.
 */
@Singleton
class MessageRepositoryImpl @Inject constructor(
    private val messageDao: MessageDao,
    private val userDao: UserDao,
    private val messageFirestoreRepository: MessageFirestoreRepository,
    private val userRepository: com.rajdeep.flow.domain.repository.UserRepository,
    private val storageRepository: StorageRepository // StorageRepository is still needed for deleteMessageAttachment
) : MessageRepository {

    private companion object {
        const val TAG = "MessageRepositoryImpl"
    }

    override fun getMessages(channelId: String): Flow<List<Message>> {
        return messageDao.getMessagesForChannel(channelId).map { messageEntities ->
            messageEntities.map { messageEntity ->
                val author = messageEntity.authorId?.let { id ->
                    userDao.getUserById(id).firstOrNull()?.let {
                        User(it.userId, it.username, it.avatarUrl, it.status, it.email)
                    }
                }
                messageEntity.toDomainModel(author)
            }
        }
    }

    override fun listenForMessagesAndSync(scope: CoroutineScope, serverId: String, channelId: String) {
        Log.d(TAG, "🔄 Starting message sync for channel $channelId on server $serverId")
        messageFirestoreRepository.getMessagesForChannel(serverId, channelId)
            .onEach { messageDtos ->
                Log.d(TAG, "📥 Received ${messageDtos.size} DTOs from Firestore for channel $channelId")
                try {
                    val authorIds = messageDtos.mapNotNull { it.authorId.takeIf { id -> id.isNotBlank() } }.distinct()
                    authorIds.forEach { authorId ->
                        try {
                            userRepository.fetchAndCacheRemoteUser(authorId)
                        } catch (e: Exception) {
                            Log.w(TAG, "⚠️ Failed to fetch user $authorId: ${e.message}")
                        }
                    }

                    val messageEntities = messageDtos.mapNotNull { dto ->
                        try {
                            dto.toEntity(channelId)
                        } catch (e: Exception) {
                            Log.e(TAG, "❌ Failed to convert DTO ${dto.messageId}: ${e.message}", e)
                            null
                        }
                    }
                    messageDao.deleteMessagesForChannel(channelId)
                    if (messageEntities.isNotEmpty()) {
                        messageDao.upsertAllMessages(messageEntities)
                        Log.d(TAG, "✅ Successfully saved ${messageEntities.size} messages to local database for $channelId")
                    } else {
                        Log.d(TAG, "⚠️ No valid message entities to save for $channelId after sync")
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "❌ Failed to sync messages for channel $channelId: ${e.message}", e)
                }
            }
            .launchIn(scope)
    }

    override suspend fun sendMessage(
        serverId: String,
        channelId: String,
        content: String,
        authorId: String,
        uploadedAttachmentUrl: String?, // Changed from attachmentUri
        attachmentName: String?,
        attachmentType: String?
    ): Boolean {
        // File upload is now handled by UploadFileUseCase and ChatViewModel.
        // This method directly receives the URL of an already uploaded file.

        val messageDto = MessageDto(
            authorId = authorId,
            content = content,
            attachmentUrl = uploadedAttachmentUrl, // Use the passed URL
            attachmentName = if (uploadedAttachmentUrl != null) attachmentName else null,
            attachmentType = if (uploadedAttachmentUrl != null) attachmentType else null
        )

        return try {
            Log.d(TAG, "Sending message DTO to Firestore: content='${content.take(30)}', attachmentUrl=$uploadedAttachmentUrl")
            messageFirestoreRepository.sendMessage(serverId, channelId, messageDto)
        } catch (e: Exception) {
            Log.e(TAG, "Error sending message to Firestore: ${e.message}", e)
            false
        }
    }

    override suspend fun editMessage(serverId: String, messageId: String, channelId: String, newContent: String, currentUserId: String): Boolean {
        return messageFirestoreRepository.editMessage(serverId, messageId, channelId, newContent, currentUserId)
    }

    override suspend fun deleteMessage(serverId: String, messageId: String, channelId: String, currentUserId: String): Boolean {
        Log.d(TAG, "Deleting message document: $messageId from Firestore.")
        return messageFirestoreRepository.deleteMessage(serverId, messageId, channelId, currentUserId)
    }

    override suspend fun deleteMessageAttachment(serverId: String, channelId: String, messageId: String, attachmentUrl: String, currentUserId: String): Boolean {
        Log.d(TAG, "Attempting to delete attachment file: $attachmentUrl for message $messageId")
        var storageDeleteSuccess = false
        try {
            storageDeleteSuccess = storageRepository.deleteFile(attachmentUrl)
            if (storageDeleteSuccess) {
                Log.d(TAG, "Successfully deleted attachment file from storage: $attachmentUrl")
            } else {
                Log.w(TAG, "Failed to delete attachment file from storage: $attachmentUrl. Message will still be deleted.")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting attachment file from storage: $attachmentUrl. Error: ${e.message}", e)
            // Policy: proceed to delete message from Firestore even if storage deletion encounters an error.
        }

        Log.d(TAG, "Proceeding to delete entire message $messageId from Firestore after attachment deletion attempt.")
        return messageFirestoreRepository.deleteMessage(serverId, messageId, channelId, currentUserId)
    }
}

private fun MessageDto.toEntity(channelId: String): MessageEntity {
    return MessageEntity(
        messageId = this.messageId.takeIf { it.isNotBlank() } ?: "msg_${UUID.randomUUID()}",
        channelId = channelId,
        authorId = this.authorId.takeIf { it.isNotBlank() },
        content = this.content,
        timestamp = this.timestamp?.time ?: System.currentTimeMillis(),
        isEdited = try { this.edited } catch (e: Exception) { false },
        editedTimestamp = try { this.editedTimestamp?.time } catch (e: Exception) { null },
        attachmentUrl = this.attachmentUrl,
        attachmentName = this.attachmentName,
        attachmentType = this.attachmentType
    )
}

private fun MessageEntity.toDomainModel(author: User?): Message {
    return Message(
        messageId = this.messageId,
        channelId = this.channelId,
        author = author,
        content = this.content,
        timestamp = Date(this.timestamp),
        isEdited = this.isEdited,
        editedTimestamp = this.editedTimestamp?.let { Date(it) },
        attachmentUrl = this.attachmentUrl,
        attachmentName = this.attachmentName,
        attachmentType = this.attachmentType
    )
}
