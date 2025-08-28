package com.rajdeep.flow.presentation.ui.main

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.rajdeep.flow.presentation.ui.server.ServerDetailScreen
import com.rajdeep.flow.presentation.ui.server.ServerListScreen
import com.rajdeep.flow.presentation.viewmodel.OneTimeServerEvent
import com.rajdeep.flow.presentation.viewmodel.ServerViewModel
import kotlinx.coroutines.launch

@Composable
fun MainScreen(
    navController: NavHostController,
    shouldNavigateToNotifications: Boolean = false
) {
    val mainContentNavController = rememberNavController()
    val serverViewModel: ServerViewModel = hiltViewModel()
    val appNavController = navController

    // Navigate to notifications tab if launched from notification
    LaunchedEffect(shouldNavigateToNotifications) {
        if (shouldNavigateToNotifications) {
            mainContentNavController.navigate(MainBottomNavItem.Notifications.route) {
                popUpTo(mainContentNavController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    var showCreateServerDialog by remember { mutableStateOf(false) }
    var showJoinServerDialog by remember { mutableStateOf(false) }
    var newServerName by remember { mutableStateOf("") }
    var joinServerName by remember { mutableStateOf("") }
    var selectedServerIconUri by remember { mutableStateOf<Uri?>(null) } // Changed from newServerIconUrl
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val oneTimeEvent by serverViewModel.oneTimeEvent.collectAsState()

    LaunchedEffect(oneTimeEvent) {
        oneTimeEvent?.let { event ->
            when (event) {
                is OneTimeServerEvent.CreationSuccess -> {
                    scope.launch {
                        snackbarHostState.showSnackbar("Server created: ${event.newServerName}")
                    }
                }
                is OneTimeServerEvent.CreationError -> {
                    scope.launch {
                        snackbarHostState.showSnackbar("Error: ${event.message}")
                    }
                }
                is OneTimeServerEvent.JoinSuccess -> {
                    scope.launch {
                        snackbarHostState.showSnackbar("Successfully joined '${event.serverName}'!")
                    }
                    showJoinServerDialog = false
                    joinServerName = ""
                }
                is OneTimeServerEvent.JoinError -> {
                    scope.launch {
                        snackbarHostState.showSnackbar("Error: ${event.message}")
                    }
                }
            }
            serverViewModel.consumeOneTimeEvent()
        }
    }

    val navBackStackEntry by mainContentNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (currentRoute == MainBottomNavItem.Home.route) {
                FloatingActionButton(onClick = { showCreateServerDialog = true }) {
                    Icon(Icons.Filled.Add, contentDescription = "Add Server")
                }
            }
        },
        bottomBar = {
            NavigationBar {
                val currentDestination = navBackStackEntry?.destination
                mainBottomNavItems.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.label) },
                        label = { Text(screen.label) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            mainContentNavController.navigate(screen.route) {
                                popUpTo(mainContentNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = mainContentNavController,
            startDestination = MainBottomNavItem.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(MainBottomNavItem.Home.route) {
                HomeContent(
                    appNavController = appNavController,
                    serverViewModel = serverViewModel,
                    onJoinServerClicked = { showJoinServerDialog = true }
                )
            }
            composable(MainBottomNavItem.Notifications.route) {
                NotificationsScreen()
            }
            composable(MainBottomNavItem.Profile.route) {
                ProfileScreen(navController = appNavController)
            }
        }
    }

    if (showCreateServerDialog) {
        CreateServerDialog(
            newServerName = newServerName,
            onNewServerNameChange = { newServerName = it },
            selectedIconUri = selectedServerIconUri, // Pass Uri state
            onIconSelected = { selectedServerIconUri = it }, // Update Uri state
            onDismissRequest = {
                showCreateServerDialog = false
                newServerName = ""
                selectedServerIconUri = null // Reset Uri state
            },
            onCreateServer = {
                serverViewModel.createServer(newServerName, selectedServerIconUri) // Pass Uri
            }
        )
    }

    if (showJoinServerDialog) {
        JoinServerDialog(
            serverName = joinServerName,
            onServerNameChange = { joinServerName = it },
            onDismissRequest = {
                showJoinServerDialog = false
                joinServerName = ""
            },
            onJoinServer = {
                serverViewModel.joinServer(joinServerName)
            }
        )
    }
}

@Composable
fun HomeContent(
    appNavController: NavHostController,
    serverViewModel: ServerViewModel,
    onJoinServerClicked: () -> Unit
) {
    val selectedServer by serverViewModel.selectedServer.collectAsState()
    val serverScreenState by serverViewModel.serverState.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(8.dp)
            ) {
                ServerListScreen(
                    navController = appNavController,
                    serverViewModel = serverViewModel,
                    onServerSelected = { server ->
                        serverViewModel.onServerSelected(server)
                    },
                    onJoinServerClicked = onJoinServerClicked
                )
            }
            Box(
                modifier = Modifier
                    .weight(3f)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(8.dp)
            ) {
                if (selectedServer != null) {
                    ServerDetailScreen(
                        server = selectedServer!!,
                        navController = appNavController
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        val placeholderText = when (serverScreenState) {
                            is com.rajdeep.flow.presentation.viewmodel.ServerScreenState.Error ->
                                (serverScreenState as com.rajdeep.flow.presentation.viewmodel.ServerScreenState.Error).message
                            is com.rajdeep.flow.presentation.viewmodel.ServerScreenState.Loading -> "Loading servers..."
                            else -> "Select or create a server to get started!"
                        }
                        Text(
                            text = placeholderText,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CreateServerDialog(
    newServerName: String,
    onNewServerNameChange: (String) -> Unit,
    selectedIconUri: Uri?,
    onIconSelected: (Uri?) -> Unit,
    onDismissRequest: () -> Unit,
    onCreateServer: () -> Unit
) {
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        onIconSelected(uri)
    }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text("Create New Server") },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                TextField(
                    value = newServerName,
                    onValueChange = onNewServerNameChange,
                    label = { Text("Server Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))

                Text("Server Icon (Optional)", style = MaterialTheme.typography.labelMedium)
                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { imagePickerLauncher.launch("image/*") }
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.outline,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (selectedIconUri != null) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(selectedIconUri)
                                .crossfade(true)
                                .build(),
                            contentDescription = "Selected server icon",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            Icons.Filled.PhotoCamera,
                            contentDescription = "Upload Icon",
                            modifier = Modifier.size(40.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                if (selectedIconUri != null) {
                    TextButton(onClick = { onIconSelected(null) }) {
                        Icon(Icons.Filled.Clear, contentDescription = "Remove Icon", modifier = Modifier.size(ButtonDefaults.IconSize))
                        Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                        Text("Remove Icon")
                    }
                } else {
                     OutlinedButton(onClick = { imagePickerLauncher.launch("image/*") }) {
                        Text("Select Icon")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (newServerName.isNotBlank()) {
                        onCreateServer()
                        onDismissRequest() 
                    }
                }
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun JoinServerDialog(
    serverName: String,
    onServerNameChange: (String) -> Unit,
    onDismissRequest: () -> Unit,
    onJoinServer: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text("Join Server") },
        text = {
            Column {
                TextField(
                    value = serverName,
                    onValueChange = onServerNameChange,
                    label = { Text("Server Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (serverName.isNotBlank()) {
                        onJoinServer()
                        // Don't dismiss here - let the success event handle it
                    }
                }
            ) {
                Text("Join")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Cancel")
            }
        }
    )
}
