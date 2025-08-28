package com.rajdeep.flow.data.remote.firebase.messaging

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.rajdeep.flow.R
import com.rajdeep.flow.presentation.ui.main.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class FlowFirebaseMessagingService : FirebaseMessagingService() {

    @Inject
    lateinit var fcmTokenManager: FCMTokenManager

    companion object {
        private const val TAG = "FlowFCMService"
        private const val CHANNEL_ID = "flow_notifications"
        private const val CHANNEL_NAME = "Flow Notifications"
        private const val CHANNEL_DESCRIPTION = "Notifications for Flow app events"
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        Log.d(TAG, "📱 FCM Message received!")
        Log.d(TAG, "📱 From: ${remoteMessage.from}")
        Log.d(TAG, "📱 Message ID: ${remoteMessage.messageId}")
        Log.d(TAG, "📱 Data payload: ${remoteMessage.data}")
        Log.d(TAG, "📱 Notification payload: ${remoteMessage.notification}")

        // Always show a notification regardless of payload type
        val title = remoteMessage.notification?.title
            ?: remoteMessage.data["title"]
            ?: "Flow Notification"

        val body = remoteMessage.notification?.body
            ?: remoteMessage.data["message"]
            ?: "New notification received"

        // Handle data payload
        if (remoteMessage.data.isNotEmpty()) {
            Log.d(TAG, "🔄 Handling data message: ${remoteMessage.data}")
            handleDataMessage(remoteMessage.data)
        } else {
            // Show notification even if no data payload
            showNotification(title, body, emptyMap())
        }

        // Handle notification payload
        remoteMessage.notification?.let { notification ->
            Log.d(TAG, "🔔 Showing notification: ${notification.title} - ${notification.body}")
            showNotification(
                title = title,
                body = body,
                data = remoteMessage.data
            )
        }
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "🔄 FCM Token refreshed: $token")

        // Send token to your server or save it locally
        fcmTokenManager.saveToken(token)
    }

    private fun handleDataMessage(data: Map<String, String>) {
        Log.d(TAG, "🔄 Handling data message: $data")

        val notificationType = data["type"]
        val title = data["title"]
        val message = data["message"]
        val serverId = data["serverId"]
        val serverName = data["serverName"]

        // Show notification based on the data
        showNotification(
            title = title ?: "Flow Notification",
            body = message ?: "You have a new notification",
            data = data
        )
    }

    private fun showNotification(title: String, body: String, data: Map<String, String>) {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            // Add flag to navigate to notifications when clicked
            putExtra("navigate_to_notifications", true)
            // Pass notification data to the activity
            data.forEach { (key, value) ->
                putExtra(key, value)
            }
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificationBuilder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(System.currentTimeMillis().toInt(), notificationBuilder.build())
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = CHANNEL_DESCRIPTION
                enableLights(true)
                enableVibration(true)
            }

            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}
