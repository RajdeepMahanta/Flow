package com.rajdeep.flow.presentation.ui.chat.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
// Consider adding an icon for deleting attachments, e.g., LinkOff or BrokenImage
// import androidx.compose.material.icons.filled.LinkOff 
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

@Composable
fun MessageContextMenu(
    onEdit: (() -> Unit)?,
    onDelete: (() -> Unit)?,
    onDeleteAttachment: (() -> Unit)? = null,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        DropdownMenu(
            expanded = true,
            onDismissRequest = onDismiss,
            offset = DpOffset(x = 0.dp, y = (-40).dp) // Position above the message
        ) {
            if (onEdit != null) {
                DropdownMenuItem(
                    text = { Text("Edit") },
                    onClick = onEdit,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit message"
                        )
                    }
                )
            }
            if (onDelete != null) {
                DropdownMenuItem(
                    text = { Text("Delete") }, // Changed text for clarity
                    onClick = onDelete,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete message"
                        )
                    }
                )
            }
            if (onDeleteAttachment != null) {
                DropdownMenuItem(
                    text = { Text("Delete Attachment") },
                    onClick = onDeleteAttachment,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Delete, // Placeholder, consider a more specific icon
                            contentDescription = "Delete attachment"
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun EditMessageDialog(
    currentContent: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var editedContent by remember { mutableStateOf(currentContent) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Message") },
        text = {
            Column {
                OutlinedTextField(
                    value = editedContent,
                    onValueChange = { editedContent = it },
                    label = { Text("Message") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = false,
                    maxLines = 5
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (editedContent.isNotBlank() && editedContent != currentContent) {
                        onSave(editedContent)
                    } else {
                        onDismiss()
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
