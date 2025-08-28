package com.rajdeep.flow.presentation.ui.main

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.rajdeep.flow.presentation.navigation.FlowNavigation
import com.rajdeep.flow.presentation.ui.theme.FlowTheme
import com.rajdeep.flow.presentation.utils.NotificationPermissionHandler
import dagger.hilt.android.AndroidEntryPoint

/**
 * The main and only Activity in the application.
 *
 * @AndroidEntryPoint annotation enables field injection in this activity, allowing it
 * to be the root for Hilt's dependency injection.
 *
 * Its primary responsibility is to set up the Jetpack Compose content, including the
 * theme and the navigation controller.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private lateinit var notificationPermissionHandler: NotificationPermissionHandler

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize notification permission handler
        notificationPermissionHandler = NotificationPermissionHandler(this)

        // Check if this activity was launched from a notification
        val shouldNavigateToNotifications = intent?.getBooleanExtra("navigate_to_notifications", false) ?: false

        setContent {
            FlowTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Request notification permission for Android 13+ compatibility
                    LaunchedEffect(Unit) {
                        notificationPermissionHandler.requestNotificationPermission { granted ->
                            if (granted) {
                                android.util.Log.d("MainActivity", "Notification permission granted")
                            } else {
                                android.util.Log.w("MainActivity", "Notification permission denied")
                            }
                        }
                    }

                    // rememberNavController() creates and remembers a NavController.
                    // This controller is the central API for the Navigation component.
                    val navController = rememberNavController()
                    // FlowNavigation composable sets up the NavHost and defines the nav graph.
                    FlowNavigation(
                        navController = navController,
                        shouldNavigateToNotifications = shouldNavigateToNotifications
                    )
                }
            }
        }
    }
}
