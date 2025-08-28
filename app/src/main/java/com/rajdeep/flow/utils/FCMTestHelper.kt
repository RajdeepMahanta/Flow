package com.rajdeep.flow.utils

import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await

object FCMTestHelper {
    private const val TAG = "FCMTestHelper"

    /**
     * Test FCM token generation and log it
     */
    suspend fun testFCMToken(): String? {
        return try {
            val token = FirebaseMessaging.getInstance().token.await()
            Log.d(TAG, "🎯 FCM Token: $token")
            Log.d(TAG, "📱 Token length: ${token.length}")
            Log.d(TAG, "✅ FCM Token generated successfully!")
            token
        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to get FCM token: ${e.message}", e)
            null
        }
    }

    /**
     * Subscribe to a test topic
     */
    suspend fun subscribeToTestTopic() {
        try {
            FirebaseMessaging.getInstance().subscribeToTopic("test")
            Log.d(TAG, "✅ Subscribed to test topic")
        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to subscribe to test topic: ${e.message}")
        }
    }
}
