package com.rajdeep.flow.presentation.ui.voice

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.rajdeep.flow.presentation.navigation.navigateToVideoCall // Assuming you have this
import com.rajdeep.flow.presentation.ui.main.components.FlowTopAppBar
import com.rajdeep.flow.presentation.ui.voice.components.VoiceControls // Import the correct VoiceControls
import com.rajdeep.flow.presentation.ui.voice.components.VoiceParticipant
import com.rajdeep.flow.presentation.viewmodel.VoiceScreenState
import com.rajdeep.flow.presentation.viewmodel.VoiceViewModel

@Composable
fun VoiceChannelScreen(
    navController: NavHostController,
    serverId: String,
    channelId: String,
    channelName: String,
    onNavigateUp: () -> Unit,
    voiceViewModel: VoiceViewModel = hiltViewModel()
) {
    val voiceState by voiceViewModel.voiceState.collectAsState()

    LaunchedEffect(channelId, serverId) { // Relaunch if channelId or serverId changes
        // The ViewModel will now fetch the currentUserId internally
        voiceViewModel.onJoinChannel(serverId, channelId)
    }

    Scaffold(
        topBar = {
            FlowTopAppBar(
                title = channelName,
                canNavigateBack = true,
                onNavigateUp = onNavigateUp
            )
        },
        bottomBar = {
            val currentVoiceState = voiceState // Capture state for use in bottomBar
            if (currentVoiceState is VoiceScreenState.Connected) {
                VoiceControls(
                    isMuted = currentVoiceState.isMuted,
                    isDeafened = currentVoiceState.isDeafened,
                    onMuteToggle = { voiceViewModel.onMuteToggle() },
                    onDeafenToggle = { voiceViewModel.onDeafenToggle() },
                    onNavigateToVideoCall = {
                        // Example navigation, adjust as per your app's logic
                        navController.navigateToVideoCall(serverId, channelId, channelName)
                    },
                    onDisconnect = {
                        voiceViewModel.onLeaveChannel()
                        // Optionally navigate up or to a different screen after disconnect
                        // onNavigateUp() // This might be too soon if onLeaveChannel is async and fails
                    }
                )
            } else {
                // Optionally, show a disabled state or an empty Box for the bottom bar
                // when not connected or in other states.
                Box {} 
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            horizontalAlignment = Alignment.CenterHorizontally // Center content for Loading/Error
        ) {
            when (val currentUiState = voiceState) {
                is VoiceScreenState.Connected -> {
                    if (currentUiState.participants.isNotEmpty()) {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(currentUiState.participants) { participant ->
                                VoiceParticipant(participant = participant)
                            }
                        }
                    } else {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No one is in the voice channel yet.")
                        }
                    }
                }
                is VoiceScreenState.Loading -> {
                    CircularProgressIndicator()
                    Text("Joining voice channel...")
                }
                is VoiceScreenState.Error -> {
                    Text("Error: ${currentUiState.message}")
                    // TODO: Add a retry button or more informative error display
                }
                is VoiceScreenState.Disconnected -> {
                    Text("Disconnected from voice channel.")
                    // TODO: Add a button to rejoin?
                }
                is VoiceScreenState.Connecting -> { // Less likely to be used if Loading covers it
                    CircularProgressIndicator()
                    Text("Connecting...")
                }
            }
        }
    }
}
