package com.rajdeep.flow.presentation.ui.chat.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * A stateless component for the message input bar.
 *
 * @param text The current text in the input field.
 * @param onTextChanged The callback to invoke when the text changes.
 * @param onSendMessage The callback to invoke when the send button is clicked.
 * @param onAttachFileClicked The callback to invoke when the attach file button is clicked.
 * @param enabled Controls whether the input fields and buttons are enabled.
 */
@Composable
fun MessageInput(
    text: String,
    onTextChanged: (String) -> Unit,
    onSendMessage: () -> Unit,
    onAttachFileClicked: () -> Unit,
    enabled: Boolean = true // Added enabled parameter
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onAttachFileClicked,
            enabled = enabled // Apply enabled state
        ) {
            Icon(Icons.Default.AttachFile, contentDescription = "Attach file")
        }
        OutlinedTextField(
            value = text,
            onValueChange = onTextChanged,
            modifier = Modifier.weight(1f),
            placeholder = { Text("Message...") },
            maxLines = 5,
            enabled = enabled // Apply enabled state
        )
        IconButton(
            onClick = onSendMessage,
            enabled = enabled // Apply enabled state
        ) {
            Icon(Icons.Default.Send, contentDescription = "Send message")
        }
    }
}
