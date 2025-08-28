package com.rajdeep.flow.presentation.ui.server

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.rajdeep.flow.presentation.ui.auth.components.AuthTextField
import com.rajdeep.flow.presentation.ui.main.components.FlowTopAppBar
import com.rajdeep.flow.presentation.viewmodel.ServerViewModel

@Composable
fun JoinServerScreen(
    navController: NavController,
    serverViewModel: ServerViewModel = hiltViewModel()
) {
    var inviteCode by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            FlowTopAppBar(
                title = "Join a Server",
                canNavigateBack = true,
                onNavigateUp = { navController.popBackStack() }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Enter an invite code to join a server.")
            Spacer(modifier = Modifier.height(16.dp))
            AuthTextField(
                value = inviteCode,
                onValueChange = { inviteCode = it },
                labelText = "Invite Code",
                keyboardType = KeyboardType.Text
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = {
                // TODO: Implement JoinServerUseCase logic
                // val currentUserId = "..."
                // serverViewModel.joinServer(inviteCode, currentUserId)
                navController.popBackStack()
            }) {
                Text("Join Server")
            }
        }
    }
}
