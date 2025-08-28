package com.rajdeep.flow.data.remote.firebase.messaging

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.rajdeep.flow.R
import com.rajdeep.flow.presentation.ui.main.MainActivity
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages the creation and display of local notifications.
 *
 * @Inject constructor tells Hilt how to create an instance of this class.
 * @Singleton ensures a single instance throughout the app's lifecycle.
 */
@Singleton
class NotificationManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    companion object {
        private const val CHANNEL_ID = "flow_messages_channel"
        private const val CHANNEL_NAME = "Flow Messages"
    }

    init {
        createNotificationChannel()
    }

    /**
     * Creates a notification channel for message notifications.
     * This is required for Android 8.0 (API level 26) and higher. It's safe to call
     * this multiple times; it will only be created if it doesn't already exist.
     */
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for new messages in Flow"
                // You can configure other channel settings here, like sounds, vibration, etc.
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    /**
     * Builds and displays a notification.
     *
     * @param title The title of the notification (e.g., the sender's name).
     * @param message The body of the notification (e.g., the message content).
     * @param notificationId A unique ID for the notification. Using the same ID will
     * update the existing notification.
     */
    fun showNotification(title: String, message: String, notificationId: Int) {
        // Create an intent that will open the app when the notification is tapped.
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent, PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher) // Replace with your app's notification icon
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true) // Notification is dismissed when the user taps on it
            .build()

        notificationManager.notify(notificationId, notification)
    }
}
