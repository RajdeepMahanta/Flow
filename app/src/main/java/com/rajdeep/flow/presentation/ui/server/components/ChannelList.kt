package com.rajdeep.flow.presentation.ui.server.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rajdeep.flow.domain.model.Channel
import com.rajdeep.flow.domain.model.Server
import com.rajdeep.flow.presentation.viewmodel.ChannelViewModel

@Composable
fun ChannelList(
    modifier: Modifier = Modifier,
    server: Server,
    onChannelSelected: (Channel) -> Unit,
    onServerMembersClick: (String) -> Unit, // New callback for server members navigation
    channelViewModel: ChannelViewModel = hiltViewModel()
) {
    // Collect channels from ViewModel instead of using hardcoded data
    val channels by channelViewModel.channels.collectAsState()
    val isLoading by channelViewModel.isLoading.collectAsState()

    // Load channels when the server changes with improved reliability
    LaunchedEffect(server.serverId) {
        android.util.Log.d("ChannelList", "Server changed to: ${server.serverId} (${server.name})")
        channelViewModel.loadChannelsForServer(server.serverId)
    }

    // Add a refresh mechanism for debugging on older Android versions
    LaunchedEffect(Unit) {
        android.util.Log.d("ChannelList", "ChannelList initialized for server: ${server.name}")
    }

    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        // Server Name Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(server.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.weight(1f))
            IconButton(
                onClick = { onServerMembersClick(server.serverId) }
            ) {
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = "View server members")
            }
        }
        Divider()

        // Debug information for troubleshooting
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Loading channels...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Show debug info if no channels and not loading
        if (!isLoading && channels.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "No channels found",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            android.util.Log.d("ChannelList", "Manual refresh triggered for server: ${server.serverId}")
                            channelViewModel.refreshChannels()
                        }
                    ) {
                        Text("Refresh Channels")
                    }
                }
            }
        }

        // Channel List
        LazyColumn(modifier = Modifier.weight(1f)) {
            // TEXT CHANNELS
            if (channels.any { it.type == "TEXT" }) {
                item {
                    Text(
                        "TEXT CHANNELS",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                items(channels.filter { it.type == "TEXT" }) { channel ->
                    ChannelItem(channel = channel, onClick = { onChannelSelected(channel) })
                }
            }

            // VOICE CHANNELS
            if (channels.any { it.type == "VOICE" }) {
                item {
                    Text(
                        "VOICE CHANNELS",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                items(channels.filter { it.type == "VOICE" }) { channel ->
                    ChannelItem(channel = channel, onClick = { onChannelSelected(channel) })
                }
            }
        }
    }
}

@Composable
fun ChannelItem(channel: Channel, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val icon = if (channel.type == "VOICE") Icons.Default.VolumeUp else Icons.Default.Tag
        Icon(icon, contentDescription = "${channel.type} channel")
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = if (channel.type == "TEXT") "#${channel.name}" else channel.name,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
