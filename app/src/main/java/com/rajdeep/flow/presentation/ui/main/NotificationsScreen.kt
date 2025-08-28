package com.rajdeep.flow.presentation.ui.main

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.rajdeep.flow.presentation.ui.components.NotificationItem
import com.rajdeep.flow.presentation.viewmodel.NotificationViewModel

@Composable
fun NotificationsScreen(
    notificationViewModel: NotificationViewModel = hiltViewModel()
) {
    val uiState by notificationViewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Show error messages
    LaunchedEffect(uiState.error) {
        uiState.error?.let { error ->
            snackbarHostState.showSnackbar(error)
            notificationViewModel.clearError()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { notificationViewModel.refreshNotifications() },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Refresh Notifications"
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Header
            Text(
                text = "Notifications",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(16.dp),
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(16.dp))

            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                uiState.notifications.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "No notifications yet",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "You'll see server and channel updates here",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Group notifications by read status - unread first
                        val unreadNotifications = uiState.notifications.filter { !it.isRead }
                        val readNotifications = uiState.notifications.filter { it.isRead }

                        if (unreadNotifications.isNotEmpty()) {
                            item {
                                Text(
                                    text = "Unread (${unreadNotifications.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }

                            items(
                                items = unreadNotifications,
                                key = { it.notificationId }
                            ) { notification ->
                                NotificationItem(
                                    notification = notification,
                                    onMarkAsRead = { notificationId ->
                                        notificationViewModel.markAsRead(notificationId)
                                    },
                                    onMarkAsUnread = { notificationId ->
                                        notificationViewModel.markAsUnread(notificationId)
                                    },
                                    onDelete = { notificationId ->
                                        notificationViewModel.deleteNotification(notificationId)
                                    }
                                )
                            }
                        }

                        if (readNotifications.isNotEmpty()) {
                            item {
                                Text(
                                    text = if (unreadNotifications.isNotEmpty()) "Read" else "All Notifications",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(
                                        top = if (unreadNotifications.isNotEmpty()) 16.dp else 8.dp,
                                        bottom = 8.dp
                                    )
                                )
                            }

                            items(
                                items = readNotifications,
                                key = { it.notificationId }
                            ) { notification ->
                                NotificationItem(
                                    notification = notification,
                                    onMarkAsRead = { notificationId ->
                                        notificationViewModel.markAsRead(notificationId)
                                    },
                                    onMarkAsUnread = { notificationId ->
                                        notificationViewModel.markAsUnread(notificationId)
                                    },
                                    onDelete = { notificationId ->
                                        notificationViewModel.deleteNotification(notificationId)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
