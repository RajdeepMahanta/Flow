package com.rajdeep.flow.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.rajdeep.flow.domain.model.Channel // Keep for ChatScreen
import com.rajdeep.flow.presentation.ui.auth.LoginScreen
import com.rajdeep.flow.presentation.ui.auth.RegisterScreen
import com.rajdeep.flow.presentation.ui.chat.ChatScreen
import com.rajdeep.flow.presentation.ui.profile.EditProfileScreen
import com.rajdeep.flow.presentation.ui.main.MainScreen
import com.rajdeep.flow.presentation.ui.main.SplashScreen
import com.rajdeep.flow.presentation.ui.server.ServerMembersScreen
import com.rajdeep.flow.presentation.ui.video.ScreenShareScreen // Added import for ScreenShareScreen
import com.rajdeep.flow.presentation.ui.video.VideoCallScreen
// import com.rajdeep.flow.presentation.ui.voice.VoiceChannelScreen // Removed

/**
 * The main navigation graph for the Flow application.
 *
 * This composable is responsible for setting up the NavHost and defining all the
 * possible navigation paths and their corresponding screens.
 *
 * @param navController The NavHostController that manages the navigation state.
 * @param shouldNavigateToNotifications Whether to navigate to notifications tab when MainScreen loads.
 */
@Composable
fun FlowNavigation(
    navController: NavHostController,
    shouldNavigateToNotifications: Boolean = false
) {
    NavHost(
        navController = navController, // This is the NavController we need to pass down
        startDestination = NavigationRoutes.SPLASH
    ) {
        // --- Splash Screen ---
        composable(NavigationRoutes.SPLASH) {
            SplashScreen(navController = navController)
        }

        // --- Authentication Graph ---
        navigation(
            startDestination = NavigationRoutes.LOGIN,
            route = NavigationRoutes.AUTH_GRAPH
        ) {
            composable(NavigationRoutes.LOGIN) {
                LoginScreen(navController = navController)
            }
            composable(NavigationRoutes.REGISTER) {
                RegisterScreen(navController = navController)
            }
            // TODO: Add composable for FORGOT_PASSWORD
        }

        // --- Main Application Graph ---
        navigation(
            startDestination = NavigationRoutes.HOME, // Assuming HOME leads to MainScreen which has bottom nav
            route = NavigationRoutes.MAIN_GRAPH
        ) {
            composable(NavigationRoutes.HOME) { // MainScreen itself, which hosts ProfileScreen etc.
                MainScreen(
                    navController = navController,
                    shouldNavigateToNotifications = shouldNavigateToNotifications
                )
            }

            // Chat Screen - separate destination for text channels
            composable(
                route = NavigationRoutes.CHAT, 
                arguments = listOf(
                    navArgument("serverId") { type = NavType.StringType },
                    navArgument("channelId") { type = NavType.StringType },
                    navArgument("channelName") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val serverId = backStackEntry.arguments?.getString("serverId") ?: ""
                val channelId = backStackEntry.arguments?.getString("channelId") ?: ""
                val channelName = backStackEntry.arguments?.getString("channelName") ?: ""

                val channel = Channel(
                    channelId = channelId,
                    serverId = serverId,
                    name = channelName,
                    type = "text", 
                    topic = null
                )

                ChatScreen(
                    channel = channel,
                    onNavigateUp = { navController.popBackStack() }
                )
            }

            // Video Call Screen
            composable(
                route = NavigationRoutes.VIDEO_CALL,
                arguments = listOf(
                    navArgument("serverId") { type = NavType.StringType },
                    navArgument("channelId") { type = NavType.StringType },
                    navArgument("channelName") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val serverId = backStackEntry.arguments?.getString("serverId") ?: ""
                val channelId = backStackEntry.arguments?.getString("channelId") ?: ""
                val channelName = backStackEntry.arguments?.getString("channelName") ?: ""

                VideoCallScreen(
                    navController = navController, // Pass NavController here
                    serverId = serverId,
                    channelId = channelId,
                    channelName = channelName,
                    onNavigateUp = { navController.popBackStack() }
                )
            }

            // Screen Share Screen
            composable(
                route = NavigationRoutes.SCREEN_SHARE,
                arguments = listOf(
                    navArgument("channelId") { type = NavType.StringType },
                    navArgument("channelName") { type = NavType.StringType },
                    navArgument("sharingUserId") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val channelId = backStackEntry.arguments?.getString("channelId") ?: ""
                val channelName = backStackEntry.arguments?.getString("channelName") ?: ""
                val sharingUserId = backStackEntry.arguments?.getString("sharingUserId") ?: ""

                ScreenShareScreen(
                    channelId = channelId,
                    channelName = channelName,
                    sharingUserId = sharingUserId,
                    onNavigateUp = { navController.popBackStack() }
                )
            }

            // Server Members Screen
            composable(
                route = NavigationRoutes.SERVER_MEMBERS, 
                arguments = listOf(
                    navArgument("serverId") { type = NavType.StringType } 
                )
            ) { backStackEntry ->
                val serverId = backStackEntry.arguments?.getString("serverId") ?: ""
                ServerMembersScreen(
                    serverId = serverId,
                    onBackClick = {
                        navController.navigate(NavigationRoutes.HOME) {
                            popUpTo(NavigationRoutes.HOME) {
                                inclusive = false
                            }
                        }
                    }
                )
            }

            composable(NavigationRoutes.EDIT_PROFILE) {
                EditProfileScreen(navController = navController)
            }
        }
    }
}
