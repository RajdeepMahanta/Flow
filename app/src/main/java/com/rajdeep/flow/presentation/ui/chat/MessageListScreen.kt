package com.rajdeep.flow.presentation.ui.chat

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rajdeep.flow.presentation.ui.chat.components.MessageItem
import com.rajdeep.flow.presentation.viewmodel.ChatScreenState

/**
 * A composable that displays the list of messages in a chat.
 *
 * @param modifier A Modifier for this composable.
 * @param chatState The current state of the chat screen, containing messages or errors.
 */
@Composable
fun MessageListScreen(
    modifier: Modifier = Modifier,
    chatState: ChatScreenState,
    currentUserId: String? = null,
    onEditMessage: (String, String) -> Unit = { _, _ -> },
    onDeleteMessage: (String) -> Unit = { },
    onDeleteAttachment: ((messageId: String, attachmentUrl: String) -> Unit)? = null // Added parameter
) {
    val listState = rememberLazyListState()

    // Automatically scroll to the bottom when a new message arrives.
    LaunchedEffect(chatState) {
        if (chatState is ChatScreenState.Success && chatState.messages.isNotEmpty()) {
            listState.animateScrollToItem(chatState.messages.size - 1)
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        when (chatState) {
            is ChatScreenState.Loading -> {
                CircularProgressIndicator()
            }
            is ChatScreenState.Success -> {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp)
                ) {
                    items(chatState.messages) { message ->
                        MessageItem(
                            message = message,
                            currentUserId = currentUserId,
                            onEditMessage = onEditMessage,
                            onDeleteMessage = onDeleteMessage,
                            onDeleteAttachment = onDeleteAttachment // Pass parameter
                        )
                    }
                }
            }
            is ChatScreenState.Error -> {
                Text(text = chatState.message)
            }
        }
    }
}
