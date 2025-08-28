package com.rajdeep.flow.presentation.ui.chat.components

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.PlayCircleOutline // Added for video/audio
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.rajdeep.flow.domain.model.Message
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MessageItem(
    message: Message,
    currentUserId: String? = null,
    onEditMessage: (String, String) -> Unit = { _, _ -> },
    onDeleteMessage: (String) -> Unit = { },
    onDeleteAttachment: ((messageId: String, attachmentUrl: String) -> Unit)? = null
) {
    var showContextMenu by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val isOwnMessage = message.author?.userId == currentUserId
    val canShowContextMenu = isOwnMessage && (message.content.isNotBlank() || message.attachmentUrl != null)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick = { },
                    onLongClick = {
                        if (canShowContextMenu) {
                            showContextMenu = true
                        }
                    }
                )
        ) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(message.author?.avatarUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = "${message.author?.username}'s avatar",
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(8.dp))

            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = message.author?.username ?: "Unknown User",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = SimpleDateFormat("h:mm a", Locale.getDefault()).format(
                            message.editedTimestamp ?: message.timestamp
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box(
                    modifier = Modifier
                        .background(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(
                                topStart = 4.dp,
                                topEnd = 12.dp,
                                bottomStart = 12.dp,
                                bottomEnd = 12.dp
                            )
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Column {
                        if (message.content.isNotBlank()) {
                            Text(text = message.content)
                        }

                        message.attachmentUrl?.let { url ->
                            if (message.content.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            when {
                                message.attachmentType?.startsWith("image/") == true -> {
                                    AsyncImage(
                                        model = ImageRequest.Builder(context)
                                            .data(url)
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = message.attachmentName ?: "Attached image",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(200.dp)
                                            .clip(RoundedCornerShape(8.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                message.attachmentType?.startsWith("video/") == true ||
                                message.attachmentType?.startsWith("audio/") == true -> {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.clickable { // Make clickable to play
                                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                                setDataAndType(Uri.parse(url), message.attachmentType)
                                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                            }
                                            try {
                                                context.startActivity(intent)
                                            } catch (e: ActivityNotFoundException) {
                                                Toast.makeText(context, "No app found to open this file", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.PlayCircleOutline,
                                            contentDescription = "Play media file",
                                            modifier = Modifier.size(40.dp) // Larger icon for play
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(text = message.attachmentName ?: "Media file")
                                    }
                                }
                                else -> { // Generic file attachment
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.AttachFile,
                                            contentDescription = "File attachment icon",
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(text = message.attachmentName ?: "Attached file")
                                    }
                                }
                            }
                        }
                    }
                }

                if (message.isEdited && message.content.isNotBlank()) {
                    Text(
                        text = "edited",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = 12.dp, top = 4.dp),
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                    )
                }
                android.util.Log.d("MessageItem", "Message ID: ${message.messageId}, isEdited: ${message.isEdited}, content: ${message.content.take(20)}, attachment: ${message.attachmentName}")
            }
        }

        if (showContextMenu) {
            val hasAttachment = message.attachmentUrl != null
            val hasText = message.content.isNotBlank()

            MessageContextMenu(
                onEdit = if (!hasAttachment && hasText) {
                    {
                        showContextMenu = false
                        showEditDialog = true
                    }
                } else null,
                onDelete = if (!hasAttachment && hasText) {
                    {
                        showContextMenu = false
                        onDeleteMessage(message.messageId)
                    }
                } else null,
                onDeleteAttachment = if (hasAttachment && onDeleteAttachment != null) {
                    {
                        showContextMenu = false
                        onDeleteAttachment(message.messageId, message.attachmentUrl!!)
                    }
                } else null,
                onDismiss = { showContextMenu = false },
                modifier = Modifier.align(Alignment.CenterEnd)
            )
        }
    }

    if (showEditDialog) {
        EditMessageDialog(
            currentContent = message.content, 
            onSave = { newContent ->
                showEditDialog = false
                onEditMessage(message.messageId, newContent)
            },
            onDismiss = { showEditDialog = false }
        )
    }
}
