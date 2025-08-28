package com.rajdeep.flow.presentation.ui.video.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CallEnd
// Removed Mic, MicOff, Headset, HeadsetOff imports as they are now in custom components
import androidx.compose.material3.Icon // Still needed for CallEnd icon
import androidx.compose.material3.IconButton // Still needed for CallEnd button
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.rajdeep.flow.presentation.ui.voice.components.DeafenButton // Added import
import com.rajdeep.flow.presentation.ui.voice.components.MuteButton // Added import

/**
 * A stateless component that displays the main controls for a video call.
 *
 * @param isMicOn The current state of the user's microphone.
 * @param isCameraOn The current state of the user's camera.
 * @param isDeafened The current state of the user's deafen status (audio output muted).
 * @param isScreenSharing The current state of screen sharing.
 * @param onMicToggle Lambda for when the microphone button is clicked.
 * @param onCameraToggle Lambda for when the camera button is clicked.
 * @param onDeafenToggle Lambda for when the deafen button is clicked.
 * @param onScreenShareToggle Lambda for when the screen share button is clicked.
 * @param onDisconnect Lambda for when the disconnect button is clicked.
 */
@Composable
fun VideoControls(
    isMicOn: Boolean,
    isCameraOn: Boolean,
    isDeafened: Boolean,
    isScreenSharing: Boolean,
    onMicToggle: () -> Unit,
    onCameraToggle: () -> Unit,
    onDeafenToggle: () -> Unit,
    onScreenShareToggle: () -> Unit,
    onDisconnect: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        // Mic Toggle Button (using custom MuteButton)
        MuteButton(isMuted = !isMicOn, onClick = onMicToggle)

        // Deafen Toggle Button (using custom DeafenButton)
        DeafenButton(isDeafened = isDeafened, onClick = onDeafenToggle)

        // Camera Toggle Button (using the existing Composable)
        CameraButton(isCameraOn = isCameraOn, onClick = onCameraToggle)

        // Screen Share Button (using the existing Composable)
        ScreenShareButton(isScreenSharing = isScreenSharing, onClick = onScreenShareToggle)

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
