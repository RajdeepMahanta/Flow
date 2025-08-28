package com.rajdeep.flow.presentation.ui.server.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rajdeep.flow.domain.model.Channel

@Composable
fun DeleteChannelDialog(
    channels: List<Channel>,
    onDismiss: () -> Unit,
    onConfirm: (Channel) -> Unit
) {
    var selectedChannel by remember { mutableStateOf<Channel?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Delete Channel") },
        text = {
            Column {
                Text(text = "Select a channel to delete:")
                Spacer(modifier = Modifier.height(16.dp))
                LazyColumn {
                    items(channels) { channel ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedChannel = channel }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedChannel?.channelId == channel.channelId,
                                onClick = { selectedChannel = channel }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = if (channel.type == "TEXT") "#${channel.name}" else channel.name)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    selectedChannel?.let { onConfirm(it) }
                },
                enabled = selectedChannel != null
            ) {
                Text("Delete")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
