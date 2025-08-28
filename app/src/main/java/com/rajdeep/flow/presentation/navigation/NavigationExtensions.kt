package com.rajdeep.flow.presentation.navigation

import androidx.navigation.NavHostController

/**
 * A collection of extension functions for NavHostController to simplify navigation calls.
 */

/**
 * Navigates to the main application graph, typically after a successful login or registration.
 * It clears the entire back stack, including the authentication graph, so the user cannot
 * navigate back to the login screen.
 *
 * @param navController The NavHostController instance.
 */
fun NavHostController.navigateToMainGraph() {
    navigate(NavigationRoutes.MAIN_GRAPH) {
        // Pop up to the start destination of the graph to avoid building up a large
        // stack of destinations on the back stack as users select items
        popUpTo(graph.startDestinationId) {
            inclusive = true
        }
        // Avoid multiple copies of the same destination when re-selecting the same item
        launchSingleTop = true
    }
}

/**
 * Navigates to the authentication graph, typically after a user logs out.
 * It clears the entire back stack to prevent the user from navigating back into the app
 * after logging out.
 *
 * @param navController The NavHostController instance.
 */
fun NavHostController.navigateToAuthGraph() {
    navigate(NavigationRoutes.AUTH_GRAPH) {
        popUpTo(graph.startDestinationId) {
            inclusive = true
        }
        launchSingleTop = true
    }
}

/**
 * A simple extension for navigating to a specific route.
 *
 * @param route The destination route string.
 */
fun NavHostController.navigateTo(route: String) {
    this.navigate(route) {
        launchSingleTop = true
    }
}

/**
 * Navigates to the chat screen for a specific channel.
 *
 * @param serverId The ID of the server to open.
 * @param channelId The ID of the channel to open.
 * @param channelName The name of the channel (passed as an argument).
 */
fun NavHostController.navigateToChat(serverId: String, channelId: String, channelName: String) {
    val route = "chat/$serverId/$channelId/$channelName"
    navigate(route) {
        launchSingleTop = true
    }
}

/**
 * Navigates to the video call screen for a specific channel.
 *
 * @param serverId The ID of the server to open.
 * @param channelId The ID of the channel to open.
 * @param channelName The name of the channel (passed as an argument).
 */
fun NavHostController.navigateToVideoCall(serverId: String, channelId: String, channelName: String) {
    val route = "video_call/$serverId/$channelId/$channelName"
    navigate(route) {
        launchSingleTop = true
    }
}

/**
 * Navigates to the screen share view for a specific channel.
 *
 * @param channelId The ID of the channel where screen sharing is happening.
 * @param channelName The name of the channel (useful for display).
 * @param sharingUserId The ID of the user whose screen is being shared.
 */
fun NavHostController.navigateToScreenShare(channelId: String, channelName: String, sharingUserId: String) {
    val route = "screen_share/$channelId/$channelName/$sharingUserId"
    navigate(route) {
        launchSingleTop = true
    }
}
