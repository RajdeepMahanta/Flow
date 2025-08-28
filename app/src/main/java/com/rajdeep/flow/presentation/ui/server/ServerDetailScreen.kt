package com.rajdeep.flow.presentation.ui.server

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.rajdeep.flow.domain.model.Server
import com.rajdeep.flow.presentation.navigation.navigateToChat
import com.rajdeep.flow.presentation.navigation.navigateToVideoCall
import com.rajdeep.flow.presentation.ui.server.components.ChannelList
import com.rajdeep.flow.presentation.viewmodel.VideoViewModel
import androidx.compose.ui.Modifier

/**
 * A screen that displays the details of a selected server, including its channels.
 * Text channels navigate to a separate chat screen, while voice channels will navigate to video call.
 *
 * @param server The currently selected server.
 * @param navController The NavHostController for navigation events.
 */
@Composable
fun ServerDetailScreen(
    server: Server,
    navController: NavHostController
) {
    // videoViewModel is instantiated here but not directly used in this composable after the change.
    // It will be used by the VideoCallScreen when navigated to.
    // val videoViewModel: VideoViewModel = hiltViewModel() // Keep if needed for other reasons, or remove if truly unused here.
    // val videoState by videoViewModel.videoState.collectAsState() // Not directly needed for this specific logic change.
    // val currentActiveVideoChannelId = videoViewModel.activeVideoChannelId // Not directly needed for this specific logic change.

    Row(modifier = Modifier.fillMaxSize()) {
        // --- Channel List ---
        ChannelList(
            modifier = Modifier.weight(1f),
            server = server,
            onChannelSelected = { channel ->
                when (channel.type) {
                    "TEXT" -> {
                        // Navigate to separate chat screen for text channels
                        navController.navigateToChat(server.serverId, channel.channelId, channel.name)
                    }
                    "VOICE" -> {
                        // Always navigate to the clicked channel.
                        // VideoViewModel's onJoinVideoCall will handle if it's re-entering the same call
                        // or starting a new one (and it should handle leaving the previous one if applicable).
                        navController.navigateToVideoCall(server.serverId, channel.channelId, channel.name)
                    }
                }
            },
            onServerMembersClick = { serverId ->
                navController.navigate("server_members/$serverId")
            }
        )

        // --- No inline chat anymore - text channels navigate to separate screen ---
        // TODO: Show server information, announcements, or other content here
        // instead of the inline chat
    }
}
