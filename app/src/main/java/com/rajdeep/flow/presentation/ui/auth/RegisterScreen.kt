package com.rajdeep.flow.presentation.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.rajdeep.flow.presentation.navigation.navigateToMainGraph
import com.rajdeep.flow.presentation.ui.auth.components.AuthButton
import com.rajdeep.flow.presentation.ui.auth.components.AuthTextField
import com.rajdeep.flow.presentation.ui.main.components.FlowTopAppBar
import com.rajdeep.flow.presentation.viewmodel.AuthScreenState
import com.rajdeep.flow.presentation.viewmodel.AuthViewModel

@Composable
fun RegisterScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel = hiltViewModel()
) {
    var username by remember { mutableStateOf("") } // Added username state
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    val authState by authViewModel.authState.collectAsState()

    LaunchedEffect(authState) {
        if (authState is AuthScreenState.Authenticated) {
            navController.navigateToMainGraph()
        }
    }

    Scaffold(
        topBar = {
            FlowTopAppBar(
                title = "Register",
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
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Create an Account", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(32.dp))

            AuthTextField( // Added Username Field
                value = username,
                onValueChange = { username = it },
                labelText = "Username",
                keyboardType = KeyboardType.Text // Or KeyboardType.Ascii
            )
            Spacer(modifier = Modifier.height(16.dp))

            AuthTextField(
                value = email,
                onValueChange = { email = it },
                labelText = "Email",
                keyboardType = KeyboardType.Email
            )
            Spacer(modifier = Modifier.height(16.dp))

            AuthTextField(
                value = password,
                onValueChange = { password = it },
                labelText = "Password",
                keyboardType = KeyboardType.Password,
                isPassword = true
            )
            Spacer(modifier = Modifier.height(16.dp))

            AuthTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                labelText = "Confirm Password",
                keyboardType = KeyboardType.Password,
                isPassword = true
            )
            Spacer(modifier = Modifier.height(24.dp))

            when (authState) {
                is AuthScreenState.Loading -> {
                    CircularProgressIndicator()
                }
                is AuthScreenState.Error -> {
                    Text(
                        text = (authState as AuthScreenState.Error).message,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
                else -> {
                    // Idle, Authenticated, Unauthenticated
                }
            }

            AuthButton(
                text = "Register",
                onClick = {
                    if (password == confirmPassword) {
                        // Pass username to onRegister
                        authViewModel.onRegister(username, email, password)
                    } else {
                        // TODO: Show a proper error message for password mismatch
                        // For now, let's update AuthState to show an error
                        authViewModel.emitPasswordMismatchError()
                    }
                },
                enabled = authState !is AuthScreenState.Loading
            )
        }
    }
}

