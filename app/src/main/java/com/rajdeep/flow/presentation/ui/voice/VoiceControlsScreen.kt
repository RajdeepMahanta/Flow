package com.rajdeep.flow.presentation.ui.voice

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import com.rajdeep.flow.presentation.navigation.navigateToVideoCall
import com.rajdeep.flow.presentation.ui.voice.components.VoiceControls
import com.rajdeep.flow.presentation.viewmodel.VoiceScreenState // Import VoiceScreenState
import com.rajdeep.flow.presentation.viewmodel.VoiceViewModel

/**
 * A stateful composable that wraps the stateless VoiceControls component.
 * It connects the UI actions to the ViewModel and handles navigation.
 *
 * @param voiceViewModel The ViewModel that manages voice call state.
 * @param navController The NavController for navigation events.
 * @param serverId The ID of the current server.
 * @param channelId The ID of the current voice channel.
 * @param channelName The name of the current voice channel.
 */
@Composable
fun VoiceControlsScreen(
    voiceViewModel: VoiceViewModel,
    navController: NavHostController,
    serverId: String,
    channelId: String,
    channelName: String,
    onNavigateUp: () -> Unit
) {
    val voiceStateValue by voiceViewModel.voiceState.collectAsState()

    val isMuted = (voiceStateValue as? VoiceScreenState.Connected)?.isMuted ?: false
    val isDeafened = (voiceStateValue as? VoiceScreenState.Connected)?.isDeafened ?: false

    VoiceControls(
        isMuted = isMuted,
        isDeafened = isDeafened,
        onMuteToggle = { voiceViewModel.onMuteToggle() },
        onDeafenToggle = { voiceViewModel.onDeafenToggle() },
        onNavigateToVideoCall = {
            navController.navigateToVideoCall(serverId, channelId, channelName)
        },
        onDisconnect = {
            voiceViewModel.onLeaveChannel()
            onNavigateUp()
        }
    )
}
