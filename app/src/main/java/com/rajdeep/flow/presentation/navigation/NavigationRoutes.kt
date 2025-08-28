package com.rajdeep.flow.presentation.navigation

/**
 * A singleton object that holds all the unique route strings for the navigation graph.
 *
 * Centralizing these constants prevents typos and makes it easy to manage the navigation
 * structure of the app. Each route corresponds to a specific composable screen.
 */
object NavigationRoutes {
    // --- Authentication Flow ---
    const val AUTH_GRAPH = "auth_graph"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val FORGOT_PASSWORD = "forgot_password"

    // --- Main App Flow ---
    const val MAIN_GRAPH = "main_graph"
    const val SPLASH = "splash"
    const val HOME = "home" // This will be the main screen with servers, channels, chat
    const val CHAT = "chat/{serverId}/{channelId}/{channelName}"
    const val VIDEO_CALL = "video_call/{serverId}/{channelId}/{channelName}"
    const val SCREEN_SHARE = "screen_share/{channelId}/{channelName}/{sharingUserId}" // Added screen share route
    const val SERVER_SETTINGS = "server_settings"
    const val SERVER_MEMBERS = "server_members/{serverId}"
    const val PROFILE = "profile"
    const val EDIT_PROFILE = "edit_profile"
    const val CREATE_SERVER = "create_server"
    const val JOIN_SERVER = "join_server"
}
