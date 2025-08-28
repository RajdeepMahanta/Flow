package com.rajdeep.flow.presentation.ui.video.components

import android.util.Log
import androidx.camera.core.Preview
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HeadsetOff
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.rajdeep.flow.domain.model.User

/**
 * A component that displays a single participant's video feed or avatar.
 *
 * @param user The participant's user data.
 * @param isCameraOn A boolean indicating if the participant's camera is on.
 * @param isMicOn A boolean indicating if the participant's microphone is on.
 * @param isDeafened A boolean indicating if the participant is deafened.
 * @param previewView The PreviewView for the local camera preview, if available.
 */
@Composable
fun VideoParticipant(
    user: User,
    isCameraOn: Boolean = true,
    isMicOn: Boolean = true,
    isDeafened: Boolean = false,
    previewView: PreviewView? = null
) {
    val borderColor = if (user.isSpeaking) MaterialTheme.colorScheme.primary else Color.Transparent
    val TAG = "VideoParticipant"

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .border(2.dp, borderColor)
            .background(Color.Black)
            .padding(2.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (isCameraOn) {
                if (previewView != null) {
                    AndroidView(
                        factory = { previewView },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Video feed for ${user.username}",
                        tint = Color.DarkGray,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            } else {
                // Log the avatar URL for debugging
                Log.d(TAG, "VideoParticipant: userId=${user.userId}, username=${user.username}, avatarUrl=${user.avatarUrl}")

                if (!user.avatarUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(user.avatarUrl)
                            .crossfade(true)
                            .listener(onError = { request, result ->
                                Log.e(TAG, "Coil error loading ${request.data}: ${result.throwable?.localizedMessage}", result.throwable)
                            })
                            .build(),
                        contentDescription = "Avatar for ${user.username}",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        error = rememberVectorPainter(image = Icons.Default.Person),
                        placeholder = rememberVectorPainter(image = Icons.Default.Person)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Camera off for ${user.username} (no URL)",
                        tint = Color.White,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
                .background(
                    MaterialTheme.colorScheme.scrim.copy(alpha = 0.6f),
                    shape = MaterialTheme.shapes.small
                )
                .padding(horizontal = 6.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = user.username,
                color = Color.White,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = if (isMicOn) Icons.Filled.Mic else Icons.Filled.MicOff,
                contentDescription = if (isMicOn) "Microphone on" else "Microphone off",
                tint = Color.White,
                modifier = Modifier.size(12.dp)
            )
            if (isDeafened) {
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Filled.HeadsetOff,
                    contentDescription = "Deafened",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}
