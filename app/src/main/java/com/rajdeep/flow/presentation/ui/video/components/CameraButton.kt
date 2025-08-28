package com.rajdeep.flow.presentation.ui.video.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable

/**
 * A simple IconButton for toggling the camera state.
 *
 * @param isCameraOn The current camera state.
 * @param onClick The lambda to be executed when the button is clicked.
 */
@Composable
fun CameraButton(isCameraOn: Boolean, onClick: () -> Unit) {
    val icon = if (isCameraOn) Icons.Default.Videocam else Icons.Default.VideocamOff
    val description = if (isCameraOn) "Turn camera off" else "Turn camera on"

    IconButton(onClick = onClick) {
        Icon(icon, contentDescription = description)
    }
}
