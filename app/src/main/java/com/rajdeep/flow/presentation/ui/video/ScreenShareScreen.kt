package com.rajdeep.flow.presentation.ui.video

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.rajdeep.flow.presentation.ui.main.components.FlowTopAppBar

/**
 * A screen that displays a user's shared screen.
 *
 * @param channelId The ID of the channel where screen sharing is occurring.
 * @param channelName The name of the channel (for the top app bar).
 * @param sharingUserId The ID of the user who is currently sharing their screen.
 * @param onNavigateUp Lambda to navigate up from this screen.
 */
@Composable
fun ScreenShareScreen(
    channelId: String,      // Added channelId
    channelName: String,    // Added channelName
    sharingUserId: String,  // Changed from User to userId
    onNavigateUp: () -> Unit // Added onNavigateUp
) {
    Scaffold(
        topBar = {
            FlowTopAppBar(
                title = channelName,
                canNavigateBack = true,
                onNavigateUp = onNavigateUp
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues) // Apply padding from Scaffold
                .background(MaterialTheme.colorScheme.inverseSurface),
            contentAlignment = Alignment.Center
        ) {
            // In a real implementation, you would use a SurfaceView or TextureView
            // from a WebRTC library to render the video stream here.
            Text(
                text = "User ID: ${sharingUserId}\nIs Sharing Their Screen", // Updated text
                color = MaterialTheme.colorScheme.inverseOnSurface,
                style = MaterialTheme.typography.titleLarge
            )
        }
    }
}
