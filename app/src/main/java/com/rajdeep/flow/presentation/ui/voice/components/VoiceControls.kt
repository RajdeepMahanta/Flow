package com.rajdeep.flow.presentation.ui.voice.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CallEnd
// Unused imports for inline icons can be removed if MuteButton/DeafenButton are self-contained with their icons
// import androidx.compose.material.icons.filled.Headset 
// import androidx.compose.material.icons.filled.HeadsetOff
// import androidx.compose.material.icons.filled.Mic
// import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Videocam 
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * A stateless component that displays the main controls for a voice/video call.
 *
 * @param isMuted The current mute state of the user.
 * @param isDeafened The current deafen state of the user.
 * @param onMuteToggle The lambda to be executed when the mute button is clicked.
 * @param onDeafenToggle The lambda to be executed when the deafen button is clicked.
 * @param onNavigateToVideoCall The lambda to be executed when the video call button is clicked.
 * @param onDisconnect The lambda to be executed when the disconnect button is clicked.
 */
@Composable
fun VoiceControls(
    isMuted: Boolean,
    isDeafened: Boolean,
    onMuteToggle: () -> Unit,
    onDeafenToggle: () -> Unit,
    onNavigateToVideoCall: () -> Unit,
    onDisconnect: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        // Use the MuteButton composable
        MuteButton(
            isMuted = isMuted,
            onClick = onMuteToggle
        )

        // Use the DeafenButton composable
        DeafenButton(
            isDeafened = isDeafened,
            onClick = onDeafenToggle
        )

        // Video Call Button
        IconButton(onClick = onNavigateToVideoCall) {
            Icon(
                imageVector = Icons.Filled.Videocam,
                contentDescription = "Toggle Video"
            )
        }
        
        // Disconnect Button
        IconButton(
            onClick = onDisconnect,
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = MaterialTheme.colorScheme.error
            )
        ) {
            Icon(Icons.Default.CallEnd, contentDescription = "Disconnect", tint = Color.White)
        }
    }
}
