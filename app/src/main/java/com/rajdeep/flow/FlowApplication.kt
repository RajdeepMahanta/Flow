package com.rajdeep.flow

import android.app.Application
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.rajdeep.flow.domain.usecase.auth.GetCurrentUserUseCase
import com.rajdeep.flow.domain.usecase.user.UpdateUserStatusUseCase
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.android.HiltAndroidApp
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

/**
 * The base Application class for the Flow app.
 *
 * The @HiltAndroidApp annotation is essential. It triggers Hilt's code generation,
 * including a base class for your application that serves as the application-level
 * dependency container. This setup is crucial for dependency injection to work
 * throughout the entire application.
 *
 * This class is declared in the AndroidManifest.xml file in the <application> tag:
 * android:name=".FlowApplication"
 */
@HiltAndroidApp
class FlowApplication : Application(), DefaultLifecycleObserver {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface ApplicationEntryPoint {
        fun updateUserStatusUseCase(): UpdateUserStatusUseCase
        fun getCurrentUserUseCase(): GetCurrentUserUseCase
        fun fcmTokenManager(): com.rajdeep.flow.data.remote.firebase.messaging.FCMTokenManager
    }

    // Application-scoped coroutine scope for lifecycle operations
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super<Application>.onCreate()

        // Initialize FCM token management
        initializeFCM()

        // Register lifecycle observer for user status management
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    override fun onStart(owner: LifecycleOwner) {
        super.onStart(owner)
        // App comes to foreground - set user online
        setUserOnline()
    }

    override fun onStop(owner: LifecycleOwner) {
        super.onStop(owner)
        // App goes to background - set user offline
        setUserOffline()
    }

    override fun onDestroy(owner: LifecycleOwner) {
        super.onDestroy(owner)
        // App is being destroyed - ensure user is set offline
        setUserOffline()
    }

    private fun setUserOnline() {
        applicationScope.launch {
            try {
                android.util.Log.d("FlowApp", "Setting user online...")
                val entryPoint = EntryPointAccessors.fromApplication(this@FlowApplication, ApplicationEntryPoint::class.java)
                val currentUser = entryPoint.getCurrentUserUseCase()().firstOrNull()
                currentUser?.let { user ->
                    android.util.Log.d("FlowApp", "Found current user: ${user.uid}, setting status to Online")
                    val success = entryPoint.updateUserStatusUseCase()(user.uid, "Online")
                    if (success) {
                        android.util.Log.d("FlowApp", "Successfully set user ${user.uid} status to Online")
                    } else {
                        android.util.Log.e("FlowApp", "Failed to set user ${user.uid} status to Online")
                    }
                } ?: run {
                    android.util.Log.w("FlowApp", "No current user found when trying to set online status")
                }
            } catch (e: Exception) {
                android.util.Log.e("FlowApp", "Exception while setting user online: ${e.message}", e)
            }
        }
    }

    private fun setUserOffline() {
        applicationScope.launch {
            try {
                android.util.Log.d("FlowApp", "Setting user offline...")
                val entryPoint = EntryPointAccessors.fromApplication(this@FlowApplication, ApplicationEntryPoint::class.java)
                val currentUser = entryPoint.getCurrentUserUseCase()().firstOrNull()
                currentUser?.let { user ->
                    android.util.Log.d("FlowApp", "Found current user: ${user.uid}, setting status to Offline")
                    val success = entryPoint.updateUserStatusUseCase()(user.uid, "Offline")
                    if (success) {
                        android.util.Log.d("FlowApp", "Successfully set user ${user.uid} status to Offline")
                    } else {
                        android.util.Log.e("FlowApp", "Failed to set user ${user.uid} status to Offline")
                    }
                } ?: run {
                    android.util.Log.w("FlowApp", "No current user found when trying to set offline status")
                }
            } catch (e: Exception) {
                android.util.Log.e("FlowApp", "Exception while setting user offline: ${e.message}", e)
            }
        }
    }

    private fun initializeFCM() {
        applicationScope.launch {
            try {
                android.util.Log.d("FlowApp", "🚀 Initializing FCM...")
                val entryPoint = EntryPointAccessors.fromApplication(this@FlowApplication, ApplicationEntryPoint::class.java)
                val fcmTokenManager = entryPoint.fcmTokenManager()

                // Initialize FCM token management
                fcmTokenManager.initialize()
                android.util.Log.d("FlowApp", "✅ FCM initialization completed")
            } catch (e: Exception) {
                android.util.Log.e("FlowApp", "❌ FCM initialization failed: ${e.message}", e)
            }
        }
    }
}
