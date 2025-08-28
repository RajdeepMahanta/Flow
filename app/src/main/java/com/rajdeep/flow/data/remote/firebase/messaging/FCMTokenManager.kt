package com.rajdeep.flow.data.remote.firebase.messaging

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging
import com.rajdeep.flow.domain.usecase.auth.GetCurrentUserUseCase
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FCMTokenManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val fcmRepository: FCMRepository
) {
    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("fcm_prefs", Context.MODE_PRIVATE)

    private val scope = CoroutineScope(Dispatchers.IO)

    companion object {
        private const val TAG = "FCMTokenManager"
        private const val KEY_FCM_TOKEN = "fcm_token"
        private const val KEY_TOKEN_UPLOADED = "token_uploaded"
    }

    /**
     * Initialize FCM token management
     */
    fun initialize() {
        scope.launch {
            try {
                val token = FirebaseMessaging.getInstance().token.await()
                Log.d(TAG, "🎯 Current FCM token: $token")
                saveToken(token)
            } catch (e: Exception) {
                Log.e(TAG, "❌ Failed to get FCM token: ${e.message}")
            }
        }
    }

    /**
     * Save FCM token locally and upload to server
     */
    fun saveToken(token: String) {
        Log.d(TAG, "💾 Saving FCM token: $token")

        // Save token locally
        sharedPreferences.edit()
            .putString(KEY_FCM_TOKEN, token)
            .putBoolean(KEY_TOKEN_UPLOADED, false)
            .apply()

        // Upload token to Firestore
        uploadTokenToFirestore(token)
    }

    /**
     * Get the current FCM token
     */
    fun getCurrentToken(): String? {
        return sharedPreferences.getString(KEY_FCM_TOKEN, null)
    }

    /**
     * Upload FCM token to Firestore for the current user
     */
    private fun uploadTokenToFirestore(token: String) {
        scope.launch {
            try {
                val currentUser = getCurrentUserUseCase().firstOrNull()
                if (currentUser != null) {
                    Log.d(TAG, "⬆️ Uploading FCM token for user: ${currentUser.uid}")

                    val success = fcmRepository.saveUserFCMToken(currentUser.uid, token)
                    if (success) {
                        sharedPreferences.edit()
                            .putBoolean(KEY_TOKEN_UPLOADED, true)
                            .apply()
                        Log.d(TAG, "✅ FCM token uploaded successfully")
                    } else {
                        Log.e(TAG, "❌ Failed to upload FCM token")
                    }
                } else {
                    Log.w(TAG, "⚠️ No current user found, token will be uploaded after login")
                }
            } catch (e: Exception) {
                Log.e(TAG, "❌ Error uploading FCM token: ${e.message}")
            }
        }
    }

    /**
     * Upload token if not already uploaded (call this after user login)
     */
    fun uploadTokenIfNeeded() {
        val token = getCurrentToken()
        val isUploaded = sharedPreferences.getBoolean(KEY_TOKEN_UPLOADED, false)

        if (token != null && !isUploaded) {
            Log.d(TAG, "🔄 Token exists but not uploaded, uploading now...")
            uploadTokenToFirestore(token)
        }
    }

    /**
     * Clear token data (call this on logout)
     */
    fun clearToken() {
        Log.d(TAG, "🗑️ Clearing FCM token data")
        sharedPreferences.edit()
            .remove(KEY_FCM_TOKEN)
            .remove(KEY_TOKEN_UPLOADED)
            .apply()

        // Remove token from Firestore
        scope.launch {
            try {
                val currentUser = getCurrentUserUseCase().firstOrNull()
                if (currentUser != null) {
                    fcmRepository.removeUserFCMToken(currentUser.uid)
                }
            } catch (e: Exception) {
                Log.e(TAG, "❌ Error removing FCM token: ${e.message}")
            }
        }
    }
}
