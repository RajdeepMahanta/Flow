package com.rajdeep.flow.presentation.viewmodel

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rajdeep.flow.data.remote.firebase.storage.UploadResult // Import UploadResult
import com.rajdeep.flow.domain.model.Channel
import com.rajdeep.flow.domain.model.Message
import com.rajdeep.flow.domain.usecase.message.DeleteMessageAttachmentUseCase
import com.rajdeep.flow.domain.usecase.message.DeleteMessageUseCase
import com.rajdeep.flow.domain.usecase.message.EditMessageUseCase
import com.rajdeep.flow.domain.usecase.message.GetMessagesUseCase
import com.rajdeep.flow.domain.usecase.message.SendMessageUseCase
import com.rajdeep.flow.domain.usecase.media.UploadFileUseCase // Corrected Import
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val getMessagesUseCase: GetMessagesUseCase,
    private val sendMessageUseCase: SendMessageUseCase,
    private val editMessageUseCase: EditMessageUseCase,
    private val deleteMessageUseCase: DeleteMessageUseCase,
    private val deleteMessageAttachmentUseCase: DeleteMessageAttachmentUseCase,
    private val uploadFileUseCase: com.rajdeep.flow.domain.usecase.media.UploadFileUseCase // Corrected Type
) : ViewModel() {

    private val _chatState = MutableStateFlow<ChatScreenState>(ChatScreenState.Loading)
    val chatState = _chatState.asStateFlow()

    private val _fileUploadState = MutableStateFlow<UploadResult?>(null)
    val fileUploadState = _fileUploadState.asStateFlow()

    fun loadMessagesForChannel(channel: Channel) {
        Log.d("ChatViewModel", "🚀 Loading messages for channel: ${channel.name} (${channel.channelId})")
        try {
            getMessagesUseCase(channel.channelId).onEach { messages ->
                _chatState.value = ChatScreenState.Success(messages)
            }.launchIn(viewModelScope)
            getMessagesUseCase.startMessageSync(
                scope = viewModelScope,
                serverId = channel.serverId,
                channelId = channel.channelId
            )
        } catch (e: Exception) {
            Log.e("ChatViewModel", "❌ Failed to load messages for channel ${channel.channelId}: ${e.message}", e)
            _chatState.value = ChatScreenState.Error("Failed to load messages: ${e.message}")
        }
    }

    fun uploadAndSendMessage(
        channel: Channel,
        content: String,
        authorId: String,
        attachmentUri: Uri,
        attachmentName: String,
        attachmentType: String?
    ) {
        Log.d("ChatViewModel", "📤 Starting file upload for message to channel: ${channel.name}")
        _fileUploadState.value = UploadResult.Loading

        viewModelScope.launch {
            // Construct the storage path here
            val safeFileName = attachmentName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val storagePath = "chat_attachments/${channel.channelId}/${System.currentTimeMillis()}_$safeFileName"
            Log.d("ChatViewModel", "   Storage path: $storagePath")

            uploadFileUseCase(attachmentUri, storagePath) // Call the correct use case with (uri, pathString)
                .collect { result ->
                    _fileUploadState.value = result
                    when (result) {
                        is UploadResult.Success -> {
                            Log.d("ChatViewModel", "✅ File uploaded successfully: ${result.downloadUrl}")
                            sendMessageInternal(
                                channel = channel,
                                content = content,
                                authorId = authorId,
                                uploadedAttachmentUrl = result.downloadUrl,
                                attachmentName = attachmentName,
                                attachmentType = attachmentType
                            )
                        }
                        is UploadResult.Failure -> {
                            Log.e("ChatViewModel", "❌ File upload failed: ${result.exception.message}", result.exception)
                        }
                        is UploadResult.Progress -> {
                            Log.d("ChatViewModel", "🔄 File upload progress: ${result.percentage}%")
                        }
                        is UploadResult.Loading -> {
                            Log.d("ChatViewModel", "⏳ File upload is loading...")
                        }
                    }
                }
        }
    }

    fun sendMessage(
        channel: Channel,
        content: String,
        authorId: String,
        attachmentUri: Uri? = null,
        attachmentName: String? = null,
        attachmentType: String? = null
    ) {
        if (attachmentUri != null && attachmentName != null) {
            uploadAndSendMessage(channel, content, authorId, attachmentUri, attachmentName, attachmentType)
        } else {
            sendMessageInternal(channel, content, authorId, null, null, null)
        }
    }

    private fun sendMessageInternal(
        channel: Channel,
        content: String,
        authorId: String,
        uploadedAttachmentUrl: String? = null,
        attachmentName: String? = null,
        attachmentType: String? = null
    ) {
        Log.d("ChatViewModel", "📞 Calling SendMessageUseCase for channel: ${channel.name}")
        viewModelScope.launch {
            val success = sendMessageUseCase(
                serverId = channel.serverId,
                channelId = channel.channelId,
                content = content,
                authorId = authorId,
                uploadedAttachmentUrl = uploadedAttachmentUrl,
                attachmentName = attachmentName,
                attachmentType = attachmentType
            )
            if (!success) {
                Log.e("ChatViewModel", "❌ Failed to send message to channel ${channel.channelId}")
                // Consider updating _fileUploadState if message send fails after successful upload
                if (uploadedAttachmentUrl != null) {
                     _fileUploadState.value = UploadResult.Failure(Exception("Message send failed after upload."))
                }
            } else {
                Log.d("ChatViewModel", "✅ Message sending process initiated for channel ${channel.channelId}")
                // Optionally reset _fileUploadState to null or Idle here if message send was successful
                 if (uploadedAttachmentUrl != null) {
                    // _fileUploadState.value = null // Or a specific SuccessIdle state
                 }
            }
        }
    }

    fun clearFileUploadState() {
        _fileUploadState.value = null
        Log.d("ChatViewModel", "🔄 File upload state cleared by UI.")
    }

    fun editMessage(channel: Channel, messageId: String, newContent: String, currentUserId: String) {
        Log.d("ChatViewModel", "✏️ Editing message: Message ID: '$messageId'")
        viewModelScope.launch {
            val success = editMessageUseCase(
                serverId = channel.serverId,
                messageId = messageId,
                channelId = channel.channelId,
                newContent = newContent,
                currentUserId = currentUserId
            )
            if (!success) Log.e("ChatViewModel", "❌ Failed to edit message $messageId")
        }
    }

    fun deleteMessage(channel: Channel, messageId: String, currentUserId: String) {
        Log.d("ChatViewModel", "🗑️ Deleting message: Message ID: '$messageId'")
        viewModelScope.launch {
            val success = deleteMessageUseCase(
                serverId = channel.serverId,
                messageId = messageId,
                channelId = channel.channelId,
                currentUserId = currentUserId
            )
            if (!success) Log.e("ChatViewModel", "❌ Failed to delete message $messageId")
        }
    }

    fun deleteAttachment(channel: Channel, messageId: String, attachmentUrl: String, currentUserId: String) {
        Log.d("ChatViewModel", "🗑️ Deleting attachment: Message ID: '$messageId'")
        viewModelScope.launch {
            val success = deleteMessageAttachmentUseCase(
                serverId = channel.serverId,
                channelId = channel.channelId,
                messageId = messageId,
                attachmentUrl = attachmentUrl,
                currentUserId = currentUserId
            )
            if (!success) Log.e("ChatViewModel", "❌ Failed to delete attachment for message $messageId")
        }
    }
}

sealed interface ChatScreenState {
    object Loading : ChatScreenState
    data class Success(val messages: List<Message>) : ChatScreenState
    data class Error(val message: String) : ChatScreenState
}
