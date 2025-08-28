package com.rajdeep.flow.presentation.ui.voice.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Headset
import androidx.compose.material.icons.filled.HeadsetOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable

/**
 * A simple IconButton for toggling the deafen state.
 *
 * @param isDeafened The current deafen state.
 * @param onClick The lambda to be executed when the button is clicked.
 */
@Composable
fun DeafenButton(isDeafened: Boolean, onClick: () -> Unit) {
    val icon = if (isDeafened) Icons.Default.HeadsetOff else Icons.Default.Headset
    val description = if (isDeafened) "Undeafen" else "Deafen"

    IconButton(onClick = onClick) {
        Icon(icon, contentDescription = description)
    }
}
