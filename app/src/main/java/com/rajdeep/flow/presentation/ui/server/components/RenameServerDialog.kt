package com.rajdeep.flow.presentation.ui.server.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

@Composable
fun RenameServerDialog(
    currentServerName: String,
    onDismiss: () -> Unit,
    onConfirm: (newName: String) -> Unit
) {
    var newServerName by remember { mutableStateOf(currentServerName) }
    var isError by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Rename Server",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Enter a new name for your server",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Server Name Input
                OutlinedTextField(
                    value = newServerName,
                    onValueChange = {
                        newServerName = it
                        isError = false
                    },
                    label = { Text("Server Name") },
                    isError = isError,
                    supportingText = if (isError) {
                        { Text("Server name cannot be empty") }
                    } else {
                        { Text("${newServerName.length}/100 characters") }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (newServerName.isBlank() || newServerName.length > 100) {
                                isError = true
                            } else {
                                onConfirm(newServerName.trim())
                            }
                        }
                    ) {
                        Text("Rename Server")
                    }
                }
            }
        }
    }
}
