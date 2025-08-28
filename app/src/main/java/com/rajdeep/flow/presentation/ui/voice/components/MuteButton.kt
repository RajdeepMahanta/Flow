package com.rajdeep.flow.presentation.ui.voice.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable

/**
 * A simple IconButton for toggling the mute state.
 *
 * @param isMuted The current mute state.
 * @param onClick The lambda to be executed when the button is clicked.
 */
@Composable
fun MuteButton(isMuted: Boolean, onClick: () -> Unit) {
    val icon = if (isMuted) Icons.Default.MicOff else Icons.Default.Mic
    val description = if (isMuted) "Unmute" else "Mute"

    IconButton(onClick = onClick) {
        Icon(icon, contentDescription = description)
    }
}
