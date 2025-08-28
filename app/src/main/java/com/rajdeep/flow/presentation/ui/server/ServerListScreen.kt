package com.rajdeep.flow.presentation.ui.server

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.rajdeep.flow.domain.model.Server
import com.rajdeep.flow.presentation.ui.server.components.ServerIcon
import com.rajdeep.flow.presentation.viewmodel.ServerScreenState
import com.rajdeep.flow.presentation.viewmodel.ServerViewModel

/**
 * A screen that displays the vertical list of servers.
 *
 * @param navController The NavController for navigation events.
 * @param serverViewModel The ViewModel that manages server state.
 * @param onServerSelected The lambda to be executed when a server is selected.
 * @param onJoinServerClicked The lambda to be executed when the join server button is clicked.
 */
@Composable
fun ServerListScreen(
    navController: NavHostController,
    serverViewModel: ServerViewModel,
    onServerSelected: (Server) -> Unit,
    onJoinServerClicked: () -> Unit
) {
    val serverState by serverViewModel.serverState.collectAsState()
    val selectedServer by serverViewModel.selectedServer.collectAsState()

    LazyColumn(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(vertical = 8.dp),
        contentPadding = PaddingValues(horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // TODO: Add a "Direct Messages" icon here

        item {
            IconButton(
                onClick = onJoinServerClicked,
                modifier = Modifier.padding(4.dp)
            ) {
                Icon(
                    Icons.Filled.Search,
                    contentDescription = "Join Server",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        item {
            Divider(thickness = 2.dp)
        }

        if (serverState is ServerScreenState.Success) {
            val servers = (serverState as ServerScreenState.Success).servers
            items(servers) { server ->
                ServerIcon(
                    server = server,
                    isSelected = server.serverId == selectedServer?.serverId,
                    onClick = { onServerSelected(server) }
                )
            }
        }
    }
}
