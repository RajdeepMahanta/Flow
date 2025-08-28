package com.rajdeep.flow.data.remote.firebase.messaging

import android.util.Log
import com.rajdeep.flow.data.remote.api.NotificationApiService
import com.rajdeep.flow.data.remote.api.ServerNotificationRequest
import com.rajdeep.flow.data.remote.api.ChannelNotificationRequest
import com.rajdeep.flow.domain.model.NotificationType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationPushService @Inject constructor(
    private val fcmRepository: FCMRepository,
    private val notificationApiService: NotificationApiService
) {
    private val scope = CoroutineScope(Dispatchers.IO)

    companion object {
        private const val TAG = "NotificationPushService"
    }

    /**
     * Send push notification to users when a new notification is created
     */
    fun sendNotificationToUsers(
        targetUserIds: List<String>,
        type: NotificationType,
        title: String,
        message: String,
        serverId: String? = null,
        serverName: String? = null,
        channelId: String? = null,
        channelName: String? = null
    ) {
        scope.launch {
            try {
                Log.d(TAG, "🚀 Sending push notification to ${targetUserIds.size} users")
                Log.d(TAG, "📋 Notification: $title - $message")

                // Actually call the backend API to send push notifications
                val request = com.rajdeep.flow.data.remote.api.GeneralNotificationRequest(
                    userIds = targetUserIds,
                    title = title,
                    message = message,
                    type = type.name,
                    data = buildMap {
                        serverId?.let { put("serverId", it) }
                        serverName?.let { put("serverName", it) }
                        channelId?.let { put("channelId", it) }
                        channelName?.let { put("channelName", it) }
                    }
                )

                val response = notificationApiService.sendGeneralNotification(request)

                if (response.isSuccessful) {
                    val result = response.body()
                    Log.d(TAG, "✅ Push notification sent successfully: ${result?.sentTo} users")
                } else {
                    Log.e(TAG, "❌ Failed to send push notification: ${response.code()} - ${response.message()}")
                }

            } catch (e: Exception) {
                Log.e(TAG, "❌ Error sending push notification: ${e.message}")
                // Log for debugging but don't fail the notification creation
                Log.d(TAG, "📋 Notification details: $title - $message - ${type.name}")
            }
        }
    }

    /**
     * Send push notification for server events
     */
    fun sendServerNotification(
        targetUserIds: List<String>,
        type: NotificationType,
        serverId: String,
        serverName: String,
        username: String? = null
    ) {
        scope.launch {
            try {
                Log.d(TAG, "🏠 Sending server notification: ${type.name} for server: $serverName")

                val request = ServerNotificationRequest(
                    targetUserIds = targetUserIds,
                    type = type.name,
                    serverId = serverId,
                    serverName = serverName,
                    username = username
                )

                val response = notificationApiService.sendServerNotification(request)

                if (response.isSuccessful) {
                    val result = response.body()
                    Log.d(TAG, "✅ Server notification sent successfully: ${result?.sentTo} users")
                } else {
                    Log.e(TAG, "❌ Failed to send server notification: ${response.code()} - ${response.message()}")
                }

            } catch (e: Exception) {
                Log.e(TAG, "❌ Error sending server notification: ${e.message}")
                // Fallback: still log the notification details for debugging
                Log.d(TAG, "📋 Server notification details: ${type.name} - $serverName - $username")
            }
        }
    }

    /**
     * Send push notification for channel events
     */
    fun sendChannelNotification(
        targetUserIds: List<String>,
        type: NotificationType,
        channelId: String,
        channelName: String,
        channelType: String,
        serverId: String,
        serverName: String,
        username: String? = null
    ) {
        scope.launch {
            try {
                Log.d(TAG, "📺 Sending channel notification: ${type.name} for channel: $channelName")

                val request = ChannelNotificationRequest(
                    targetUserIds = targetUserIds,
                    type = type.name,
                    channelId = channelId,
                    channelName = channelName,
                    channelType = channelType,
                    serverId = serverId,
                    serverName = serverName,
                    username = username
                )

                val response = notificationApiService.sendChannelNotification(request)

                if (response.isSuccessful) {
                    val result = response.body()
                    Log.d(TAG, "✅ Channel notification sent successfully: ${result?.sentTo} users")
                } else {
                    Log.e(TAG, "❌ Failed to send channel notification: ${response.code()} - ${response.message()}")
                }

            } catch (e: Exception) {
                Log.e(TAG, "❌ Error sending channel notification: ${e.message}")
                // Fallback: still log the notification details for debugging
                Log.d(TAG, "📋 Channel notification details: ${type.name} - $channelName - $serverName")
            }
        }
    }

    private fun generateServerNotificationContent(
        type: NotificationType,
        serverName: String,
        username: String?
    ): Pair<String, String> {
        return when (type) {
            NotificationType.SERVER_JOINED -> {
                "New Member Joined" to if (username != null) {
                    "$username joined the server \"$serverName\""
                } else {
                    "Someone joined the server \"$serverName\""
                }
            }
            NotificationType.SERVER_LEFT -> {
                "Member Left" to if (username != null) {
                    "$username left the server \"$serverName\""
                } else {
                    "Someone left the server \"$serverName\""
                }
            }
            NotificationType.MEMBER_KICKED -> {
                if (username != null) {
                    "Member Kicked" to "$username was kicked from \"$serverName\""
                } else {
                    "You Were Kicked" to "You were kicked from the server \"$serverName\""
                }
            }
            NotificationType.SERVER_CREATED -> {
                "Server Created" to "Server \"$serverName\" was created"
            }
            NotificationType.SERVER_DELETED -> {
                "Server Deleted" to "Server \"$serverName\" was deleted"
            }
            NotificationType.SERVER_RENAMED -> {
                "Server Renamed" to "Server was renamed to \"$serverName\""
            }
            else -> {
                "Server Update" to "Server \"$serverName\" was updated"
            }
        }
    }

    private fun generateChannelNotificationContent(
        type: NotificationType,
        channelName: String,
        channelType: String,
        serverName: String,
        username: String?
    ): Pair<String, String> {
        return when (type) {
            NotificationType.CHANNEL_CREATED -> {
                "Channel Created" to "New $channelType channel \"$channelName\" was created in \"$serverName\""
            }
            NotificationType.CHANNEL_DELETED -> {
                "Channel Deleted" to "Channel \"$channelName\" was deleted from \"$serverName\""
            }
            NotificationType.CHANNEL_RENAMED -> {
                "Channel Renamed" to "Channel was renamed to \"$channelName\" in \"$serverName\""
            }
            else -> {
                "Channel Update" to "Channel \"$channelName\" was updated in \"$serverName\""
            }
        }
    }
}
