package com.rajdeep.flow.presentation.ui.chat

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.rajdeep.flow.data.remote.firebase.storage.UploadResult // Import UploadResult
import com.rajdeep.flow.domain.model.Channel
import com.rajdeep.flow.presentation.ui.main.components.FlowTopAppBar
import com.rajdeep.flow.presentation.viewmodel.AuthViewModel
import com.rajdeep.flow.presentation.viewmodel.ChatViewModel

/**
 * The main composable for the chat screen. It orchestrates the display of the
 * message list and the message input area.
 *
 * @param channel The channel for which the chat is being displayed.
 * @param onNavigateUp The action to perform when the back button is pressed.
 * @param chatViewModel The ViewModel that manages the chat state.
 */
@Composable
fun ChatScreen(
    channel: Channel,
    onNavigateUp: () -> Unit,
    chatViewModel: ChatViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    // Start loading messages for this channel when the screen is composed.
    chatViewModel.loadMessagesForChannel(channel)

    val chatState by chatViewModel.chatState.collectAsState()
    val currentUser by authViewModel.getCurrentUserUseCase().collectAsState(initial = null)
    val fileUploadState by chatViewModel.fileUploadState.collectAsState() // Collect file upload state

    Scaffold(
        topBar = {
            FlowTopAppBar(
                title = "#${channel.name}",
                canNavigateBack = true,
                onNavigateUp = onNavigateUp,
                isCompact = true,
                useTransparentBackground = true
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // The message list will take up all available space.
            MessageListScreen(
                modifier = Modifier.weight(1f),
                chatState = chatState,
                currentUserId = currentUser?.uid,
                onEditMessage = { messageId, newContent ->
                    currentUser?.uid?.let { userId ->
                        chatViewModel.editMessage(channel, messageId, newContent, userId)
                    }
                },
                onDeleteMessage = { messageId ->
                    currentUser?.uid?.let { userId ->
                        chatViewModel.deleteMessage(channel, messageId, userId)
                    }
                },
                onDeleteAttachment = { messageId, attachmentUrl ->
                    currentUser?.uid?.let { userId ->
                        chatViewModel.deleteAttachment(channel, messageId, attachmentUrl, userId)
                    }
                }
            )

            // The message input bar at the bottom.
            MessageInputScreen(
                onSendMessage = { content, uri, name, type ->
                    currentUser?.uid?.let { currentUserId ->
                        chatViewModel.sendMessage(
                            channel = channel,
                            content = content,
                            authorId = currentUserId,
                            attachmentUri = uri,
                            attachmentName = name,
                            attachmentType = type
                        )
                    }
                },
                uploadState = fileUploadState, // Pass upload state
                onClearUploadState = { chatViewModel.clearFileUploadState() } // Pass clear state callback
            )
        }
    }
}
