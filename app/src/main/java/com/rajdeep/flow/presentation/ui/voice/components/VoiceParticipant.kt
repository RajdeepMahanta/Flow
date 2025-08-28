package com.rajdeep.flow.presentation.ui.voice.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HeadsetOff // Import HeadsetOff icon
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.rajdeep.flow.domain.model.VoiceParticipant

/**
 * A component that displays a single participant in a voice channel.
 *
 * @param participant The participant's data to display.
 */
@Composable
fun VoiceParticipant(participant: VoiceParticipant) {
    val borderColor = if (participant.isSpeaking) MaterialTheme.colorScheme.primary else Color.Transparent

    Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(participant.avatarUrl)
                .crossfade(true)
                .build(),
            contentDescription = "${participant.username}'s avatar",
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .border(2.dp, borderColor, CircleShape),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = participant.username,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        if (participant.isMuted) {
            Icon(
                imageVector = Icons.Default.MicOff,
                contentDescription = "Muted",
                tint = MaterialTheme.colorScheme.onSurfaceVariant // Changed tint for better visibility
            )
        }
        // Add a spacer if both icons might be shown
        if (participant.isMuted && participant.isDeafened) {
            Spacer(modifier = Modifier.width(4.dp))
        }
        if (participant.isDeafened) {
            Icon(
                imageVector = Icons.Default.HeadsetOff,
                contentDescription = "Deafened",
                tint = MaterialTheme.colorScheme.onSurfaceVariant // Changed tint for better visibility
            )
        }
    }
}
