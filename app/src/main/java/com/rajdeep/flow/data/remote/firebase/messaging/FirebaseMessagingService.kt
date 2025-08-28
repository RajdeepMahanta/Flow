package com.rajdeep.flow.data.remote.firebase.messaging

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint

/**
 * Service for handling Firebase Cloud Messaging (FCM) messages.
 *
 * This service receives messages from FCM when the app is in the foreground or background.
 * It also handles the generation and refreshing of FCM registration tokens.
 *
 * @AndroidEntryPoint enables Hilt dependency injection in this service.
 */
@AndroidEntryPoint
class FirebaseMessagingService : FirebaseMessagingService() {

    private val tag = "FirebaseMsgService"

    /**
     * Called when a new FCM registration token is generated.
     *
     * This token is used to send messages to this specific app instance.
     * You should send this token to your application server to keep it updated.
     *
     * @param token The new FCM registration token.
     */
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(tag, "Refreshed token: $token")
        // TODO: Implement this method to send token to your app server.
        // sendRegistrationToServer(token)
    }

    /**
     * Called when a message is received from FCM.
     *
     * This method is called when the app is in the foreground. If the app is in the
     * background or terminated, and the message includes a notification payload,
     * the notification is handled by the system tray. If the message includes only
     * a data payload, this method is called when the app is in the foreground,
     * and you need to handle the data payload here.
     *
     * @param remoteMessage Object representing the message received from FCM.
     */
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        Log.d(tag, "From: ${remoteMessage.from}")

        // Check if message contains a data payload.
        remoteMessage.data.isNotEmpty().let {
            Log.d(tag, "Message data payload: " + remoteMessage.data)
            // TODO: Handle data payload (e.g., for custom in-app notifications or updates)
            // Example: if (remoteMessage.data.containsKey("custom_key")) {
            //     val value = remoteMessage.data["custom_key"]
            //     // Process value
            // }
        }

        // Check if message contains a notification payload.
        remoteMessage.notification?.let {
            Log.d(tag, "Message Notification Body: ${it.body}")
            // TODO: Handle notification payload if needed (e.g., display custom notification)
            // This is usually handled by the system tray if the app is in the background,
            // but you can customize the behavior here if the app is in the foreground.
        }

        // Example: Display a custom notification
        // if (remoteMessage.notification != null) {
        //     showNotification(remoteMessage.notification?.title, remoteMessage.notification?.body)
        // }
    }

    // Example helper function to display a notification
    // private fun showNotification(title: String?, message: String?) {
    //     // Implement your notification logic here using NotificationManager
    //     // Remember to create a notification channel for Android O and above.
    // }

    // private fun sendRegistrationToServer(token: String?) {
    //     // TODO: Implement this method to send token to your app server.
    //     // This could involve making a network request to your backend.
    // }
}
