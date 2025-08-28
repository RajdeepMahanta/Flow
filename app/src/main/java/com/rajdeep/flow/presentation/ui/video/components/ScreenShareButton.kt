package com.rajdeep.flow.presentation.ui.video.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ScreenShare
import androidx.compose.material.icons.filled.StopScreenShare
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable

/**
 * A simple IconButton for toggling the screen share state.
 *
 * @param isScreenSharing The current screen share state.
 * @param onClick The lambda to be executed when the button is clicked.
 */
@Composable
fun ScreenShareButton(isScreenSharing: Boolean, onClick: () -> Unit) {
    val icon = if (isScreenSharing) Icons.Default.StopScreenShare else Icons.Default.ScreenShare
    val description = if (isScreenSharing) "Stop sharing" else "Start sharing"

    IconButton(onClick = onClick) {
        Icon(icon, contentDescription = description)
    }
}
