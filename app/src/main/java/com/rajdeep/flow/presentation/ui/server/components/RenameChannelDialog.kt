package com.rajdeep.flow.presentation.ui.server.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.rajdeep.flow.domain.model.Channel

@Composable
fun RenameChannelDialog(
    channels: List<Channel>,
    onDismiss: () -> Unit,
    onConfirm: (channel: Channel, newName: String) -> Unit
) {
    var selectedChannel by remember { mutableStateOf<Channel?>(null) }
    var newChannelName by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    // Update the new name field when a channel is selected
    LaunchedEffect(selectedChannel) {
        selectedChannel?.let { channel ->
            newChannelName = channel.name
        }
    }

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
                    text = "Rename Channel",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                if (channels.isEmpty()) {
                    Text(
                        text = "No channels available to rename",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = "Select a channel to rename",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Channel Selection List
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        )
                    ) {
                        LazyColumn(
                            modifier = Modifier.padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(channels) { channel ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .selectable(
                                            selected = selectedChannel?.channelId == channel.channelId,
                                            onClick = {
                                                selectedChannel = channel
                                                isError = false
                                            },
                                            role = Role.RadioButton
                                        )
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = selectedChannel?.channelId == channel.channelId,
                                        onClick = null
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = if (channel.type == "TEXT") Icons.Default.Tag else Icons.Default.Mic,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (channel.type == "TEXT") "#${channel.name}" else channel.name,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }

                    // New Channel Name Input
                    selectedChannel?.let { channel ->
                        OutlinedTextField(
                            value = newChannelName,
                            onValueChange = {
                                newChannelName = it
                                isError = false
                            },
                            label = { Text("New Channel Name") },
                            prefix = {
                                Text(
                                    text = if (channel.type == "TEXT") "#" else "",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            isError = isError,
                            supportingText = if (isError) {
                                { Text("Channel name cannot be empty") }
                            } else null,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                }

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
                            val channel = selectedChannel
                            if (channel == null || newChannelName.isBlank()) {
                                isError = true
                            } else {
                                onConfirm(channel, newChannelName.trim())
                            }
                        },
                        enabled = selectedChannel != null && channels.isNotEmpty()
                    ) {
                        Text("Rename Channel")
                    }
                }
            }
        }
    }
}
