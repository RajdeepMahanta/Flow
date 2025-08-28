package com.rajdeep.flow.presentation.ui.main

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector

sealed class MainBottomNavItem(val route: String, val icon: ImageVector, val label: String) {
    object Home : MainBottomNavItem("home_content", Icons.Filled.Home, "Home")
    object Notifications : MainBottomNavItem("notifications_content", Icons.Filled.Notifications, "Notifications")
    object Profile : MainBottomNavItem("profile_content", Icons.Filled.Person, "Profile")
}

val mainBottomNavItems = listOf(
    MainBottomNavItem.Home,
    MainBottomNavItem.Notifications,
    MainBottomNavItem.Profile
)