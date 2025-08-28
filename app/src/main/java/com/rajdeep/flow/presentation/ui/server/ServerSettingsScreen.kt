package com.rajdeep.flow.presentation.ui.server

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.rajdeep.flow.presentation.ui.main.components.FlowTopAppBar

@Composable
fun ServerSettingsScreen(
    navController: NavController,
    serverId: String?
) {
    Scaffold(
        topBar = {
            FlowTopAppBar(
                title = "Server Settings",
                canNavigateBack = true,
                onNavigateUp = { navController.popBackStack() }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Text("Settings for server: $serverId")
            // TODO: Add various settings options here like:
            // - Change server name/icon
            // - Manage roles and permissions
            // - View/manage members
            // - Delete server
        }
    }
}
