package com.rajdeep.flow.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MarkEmailUnread
import androidx.compose.material.icons.filled.RemoveCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.rajdeep.flow.domain.model.Notification
import com.rajdeep.flow.domain.model.NotificationType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun NotificationItem(
    notification: Notification,
    onMarkAsRead: (String) -> Unit,
    onMarkAsUnread: (String) -> Unit,
    onDelete: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val timeFormatter = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
    val formattedTime = timeFormatter.format(Date(notification.timestamp))

    val density = LocalDensity.current
    val swipeThreshold = with(density) { 120.dp.toPx() }

    var offsetX by remember { mutableFloatStateOf(0f) }

    Box {
        // Background for swipe actions
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    when {
                        offsetX < -swipeThreshold -> {
                            // Swipe left - delete action (red background)
                            MaterialTheme.colorScheme.error
                        }
                        offsetX > swipeThreshold && notification.isRead -> {
                            // Swipe right - mark as unread action (primary color)
                            MaterialTheme.colorScheme.primaryContainer
                        }
                        else -> {
                            // Default background
                            MaterialTheme.colorScheme.surface
                        }
                    },
                    RoundedCornerShape(12.dp)
                )
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left side - Delete (swipe left reveals this)
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (offsetX < -swipeThreshold) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.onError,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Delete",
                        color = MaterialTheme.colorScheme.onError,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Right side - Mark as Unread (swipe right reveals this)
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (offsetX > swipeThreshold && notification.isRead) {
                    Text(
                        text = "Mark as Unread",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.MarkEmailUnread,
                        contentDescription = "Mark as Unread",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        // Main notification card
        Card(
            modifier = modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetX.roundToInt(), 0) }
                .pointerInput(notification.notificationId) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            when {
                                offsetX < -swipeThreshold -> {
                                    // Swipe left - delete
                                    onDelete(notification.notificationId)
                                }
                                offsetX > swipeThreshold && notification.isRead -> {
                                    // Swipe right - mark as unread (only for read notifications)
                                    onMarkAsUnread(notification.notificationId)
                                }
                            }
                            offsetX = 0f
                        }
                    ) { _, dragAmount ->
                        // Update offset based on drag
                        val newOffset = offsetX + dragAmount
                        offsetX = when {
                            // Allow left swipe for delete (any notification)
                            newOffset < 0 -> newOffset.coerceAtLeast(-swipeThreshold * 1.5f)
                            // Allow right swipe for mark as unread (only read notifications)
                            newOffset > 0 && notification.isRead -> newOffset.coerceAtMost(swipeThreshold * 1.5f)
                            // Don't allow right swipe for unread notifications
                            else -> 0f
                        }
                    }
                }
                .clickable {
                    if (!notification.isRead) {
                        onMarkAsRead(notification.notificationId)
                    }
                },
            colors = CardDefaults.cardColors(
                containerColor = if (notification.isRead) {
                    MaterialTheme.colorScheme.surface
                } else {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                }
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                // Notification Icon
                NotificationIcon(
                    type = notification.type,
                    isRead = notification.isRead
                )

                Spacer(modifier = Modifier.width(12.dp))

                // Notification Content
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = notification.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = if (notification.isRead) FontWeight.Normal else FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )

                        Text(
                            text = formattedTime,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.padding(vertical = 2.dp))

                    Text(
                        text = notification.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )

                    // Show channel type for channel notifications
                    if (notification.channelType != null) {
                        Spacer(modifier = Modifier.padding(vertical = 2.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (notification.channelType == "voice") {
                                    Icons.AutoMirrored.Filled.VolumeUp
                                } else {
                                    Icons.AutoMirrored.Filled.Message
                                },
                                contentDescription = notification.channelType,
                                modifier = Modifier.size(12.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${notification.channelType.replaceFirstChar { it.uppercase() }} Channel",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // Unread indicator
                if (!notification.isRead) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
            }
        }
    }
}

@Composable
private fun NotificationIcon(
    type: NotificationType,
    isRead: Boolean
) {
    val (icon, color) = when (type) {
        NotificationType.SERVER_JOINED -> Icons.Default.Group to Color(0xFF4CAF50)
        NotificationType.SERVER_LEFT -> Icons.AutoMirrored.Filled.ExitToApp to Color(0xFFFF9800)
        NotificationType.MEMBER_KICKED -> Icons.Default.RemoveCircle to Color(0xFFF44336)
        NotificationType.SERVER_CREATED -> Icons.Default.Add to Color(0xFF2196F3)
        NotificationType.SERVER_DELETED -> Icons.Default.Delete to Color(0xFFF44336)
        NotificationType.SERVER_ICON_CHANGED -> Icons.Default.Image to Color(0xFF9C27B0)
        NotificationType.SERVER_RENAMED -> Icons.Default.Edit to Color(0xFF607D8B)
        NotificationType.CHANNEL_CREATED -> Icons.Default.Add to Color(0xFF00BCD4)
        NotificationType.CHANNEL_DELETED -> Icons.Default.Delete to Color(0xFFE91E63)
        NotificationType.CHANNEL_RENAMED -> Icons.Default.Edit to Color(0xFF795548)
    }

    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(
                color.copy(alpha = if (isRead) 0.3f else 0.8f)
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = type.name,
            modifier = Modifier.size(20.dp),
            tint = Color.White
        )
    }
}
