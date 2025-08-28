package com.rajdeep.flow.presentation.service

import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.DisplayMetrics
import android.util.Log
import android.view.Surface
import android.view.WindowManager
import androidx.core.app.NotificationCompat

class ScreenCaptureService : Service() {

    private var mediaProjection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private val handler = Handler(Looper.getMainLooper())

    companion object {
        private const val TAG = "ScreenCaptureService"
        private const val NOTIFICATION_ID = 123
        private const val NOTIFICATION_CHANNEL_ID = "ScreenCaptureChannel"
        private const val NOTIFICATION_CHANNEL_NAME = "Screen Capture"
        const val ACTION_START = "ACTION_START"
        const val ACTION_STOP = "ACTION_STOP"
        const val ACTION_SET_SURFACE = "ACTION_SET_SURFACE" // New action

        const val EXTRA_RESULT_CODE = "EXTRA_RESULT_CODE"
        const val EXTRA_DATA = "EXTRA_DATA"

        fun isRunning(context: Context): Boolean {
            val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as android.app.ActivityManager
            for (service in activityManager.getRunningServices(Int.MAX_VALUE)) {
                if (ScreenCaptureService::class.java.name == service.service.className) {
                    return true
                }
            }
            return false
        }

        var previewSurface: Surface? = null
            @Synchronized get
            @Synchronized set
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        Log.d(TAG, "Service onCreate")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "onStartCommand received action: ${intent?.action}")
        when (intent?.action) {
            ACTION_START -> {
                val resultCode = intent.getIntExtra(EXTRA_RESULT_CODE, Activity.RESULT_CANCELED)
                val data: Intent? = intent.getParcelableExtra(EXTRA_DATA)

                if (resultCode == Activity.RESULT_OK && data != null) {
                    Log.d(TAG, "ACTION_START: Valid result code (RESULT_OK) and data. Attempting to start foreground.")
                    try {
                        startForeground(NOTIFICATION_ID, createNotification())
                        Log.d(TAG, "ACTION_START: startForeground called. Proceeding to startScreenCapture.")
                        startScreenCapture(resultCode, data)
                    } catch (e: Exception) {
                        Log.e(TAG, "ACTION_START: CRITICAL_ERROR starting foreground or capture", e)
                        stopSelf()
                    }
                } else {
                    Log.e(TAG, "ACTION_START: MediaProjection permission not granted or data missing. ResultCode: $resultCode, Data is null: ${data == null}")
                    stopSelf()
                }
            }
            ACTION_STOP -> {
                Log.d(TAG, "ACTION_STOP: Stopping screen capture and service.")
                stopScreenCaptureAndService()
            }
            ACTION_SET_SURFACE -> {
                Log.d(TAG, "ACTION_SET_SURFACE: Attempting to set surface on VirtualDisplay. Current surface: $previewSurface")
                if (virtualDisplay != null) {
                    try {
                        virtualDisplay?.surface = previewSurface // Directly set the surface
                        Log.d(TAG, "ACTION_SET_SURFACE: Successfully set surface on VirtualDisplay.")
                    } catch (e: Exception) {
                        Log.e(TAG, "ACTION_SET_SURFACE: Error setting surface on VirtualDisplay", e)
                    }
                } else {
                    Log.w(TAG, "ACTION_SET_SURFACE: VirtualDisplay is null, cannot set surface.")
                }
            }
        }
        return START_NOT_STICKY
    }

    private fun startScreenCapture(resultCode: Int, data: Intent) {
        if (mediaProjection != null) {
            Log.w(TAG, "startScreenCapture: Screen capture already in progress.")
            return
        }
        Log.d(TAG, "startScreenCapture: Initializing MediaProjection.")
        val mediaProjectionManager = applicationContext.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        try {
            mediaProjection = mediaProjectionManager.getMediaProjection(resultCode, data)
        } catch (e: Exception) {
            Log.e(TAG, "startScreenCapture: Exception during getMediaProjection", e)
            stopScreenCaptureAndService()
            return
        }

        mediaProjection?.registerCallback(object : MediaProjection.Callback() {
            override fun onStop() {
                super.onStop()
                Log.d(TAG, "MediaProjection.Callback: onStop() called.")
                stopScreenCaptureAndService()
            }
        }, handler)

        val displayMetrics = DisplayMetrics()
        val windowManager = applicationContext.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        windowManager.defaultDisplay.getMetrics(displayMetrics)

        try {
            val surfaceToRender = previewSurface
            Log.d(TAG, "startScreenCapture: Using surface for VirtualDisplay: ${if (surfaceToRender != null) "previewSurface" else "null (no preview)"}")
            virtualDisplay = mediaProjection?.createVirtualDisplay(
                "ScreenCapture",
                displayMetrics.widthPixels,
                displayMetrics.heightPixels,
                displayMetrics.densityDpi,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                surfaceToRender, 
                null,
                handler
            )
            Log.d(TAG, "startScreenCapture: VirtualDisplay created successfully with initial surface: $surfaceToRender")
        } catch (e: Exception) {
            Log.e(TAG, "startScreenCapture: Exception during createVirtualDisplay", e)
            stopScreenCaptureAndService()
        }
    }

    private fun stopScreenCaptureAndService() {
        stopScreenCapture()
        Log.d(TAG, "stopScreenCaptureAndService: Stopping service (stopSelf).")
        stopSelf()
    }

    private fun stopScreenCapture() {
        // Important: Ensure VirtualDisplay is released before its surface is (if managed externally)
        // However, previewSurface is static and its lifecycle is tied to VideoCallScreen's SurfaceView.
        Log.d(TAG, "stopScreenCapture: Releasing screen capture resources...")
        try {
            virtualDisplay?.release()
        } catch (e: Exception) {
            Log.e(TAG, "stopScreenCapture: Exception releasing VirtualDisplay", e)
        }
        virtualDisplay = null
        try {
            mediaProjection?.stop()
        } catch (e: Exception) {
            Log.e(TAG, "stopScreenCapture: Exception stopping MediaProjection", e)
        }
        mediaProjection = null
        previewSurface = null // Clear the static preview surface reference
        Log.d(TAG, "stopScreenCapture: Screen capture resources released. Preview surface cleared.")
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                NOTIFICATION_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        Log.d(TAG, "Creating notification for foreground service.")
        return NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setContentTitle("Screen Sharing Active")
            .setContentText("You are currently sharing your screen.")
            .setSmallIcon(android.R.drawable.ic_media_play) 
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .build()
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "Service onDestroy. Ensuring resources are cleaned up.")
        stopScreenCapture() 
        handler.removeCallbacksAndMessages(null)
    }
}
